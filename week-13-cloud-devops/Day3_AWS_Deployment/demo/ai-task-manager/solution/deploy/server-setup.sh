#!/bin/bash
# =====================================================================
# EC2 "User data" (Week 13 Day 3): paste this into Advanced details → User data when you launch
# the instance. It runs ONCE, as root, on the first boot of Amazon Linux 2023.
# Log of this script on the server: sudo cat /var/log/cloud-init-output.log
# =====================================================================
set -euxo pipefail

# 1. Docker, started now and on every boot
dnf update -y
dnf install -y docker
systemctl enable --now docker
usermod -aG docker ec2-user          # ec2-user can run docker without sudo (after logging in again)

# 2. Docker Compose v2 (the "docker compose" command); Amazon Linux doesn't package it
mkdir -p /usr/local/lib/docker/cli-plugins
curl -fsSL "https://github.com/docker/compose/releases/latest/download/docker-compose-linux-$(uname -m)" \
     -o /usr/local/lib/docker/cli-plugins/docker-compose
chmod +x /usr/local/lib/docker/cli-plugins/docker-compose

# 3. 2 GB of swap: Spring Boot + the embedding model need more memory than a small instance has
dd if=/dev/zero of=/swapfile bs=1M count=2048
chmod 600 /swapfile
mkswap /swapfile
swapon /swapfile
echo '/swapfile swap swap defaults 0 0' >> /etc/fstab

# 4. The folder the pipeline deploys into
mkdir -p /opt/taskmanager
chown ec2-user:ec2-user /opt/taskmanager
