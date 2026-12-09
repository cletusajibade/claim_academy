# Deploying the Task Manager to AWS — step by step

```
                    https://tasks.example.com
 browser ──────────────────────────────────────► EC2 (Amazon Linux 2023, Docker)
                                                   ├─ caddy :80/:443  HTTPS (Let's Encrypt) ─► web
                                                   ├─ web   nginx: React files, /api → api
                                                   └─ api   Spring Boot :8080 (not public) ──► RDS PostgreSQL :5432 (not public)
 GitHub Actions ── push images ──► ghcr.io ◄── docker compose pull ── deploy.sh (called over SSH by the pipeline)
```

Do the steps in order. Write down every value marked 📝: you need them later.
Region: pick ONE (e.g. `us-east-1`) and use it for everything.

## 0. Protect your wallet first (5 min)

1. **Billing and Cost Management → Budgets → Create budget → Zero spend budget** (or a monthly budget of $5), with your email.
2. New accounts (Free plan) get credits; check them under **Billing → Credits**. Everything below fits in them if you
   **stop or delete what you don't use** (step 9).

## 1. A key pair for SSH (2 min)

**EC2 → Key pairs → Create key pair**: name `taskmanager-key`, type ED25519, format `.pem`. The file downloads ONCE. 📝
```bash
mv ~/Downloads/taskmanager-key.pem ~/.ssh/ && chmod 400 ~/.ssh/taskmanager-key.pem   # Windows: Git Bash
```

## 2. Security groups: the firewall (5 min)

**EC2 → Security groups → Create**:

| Name | Inbound rules | Why |
|---|---|---|
| `taskmanager-web` | SSH 22 from **My IP** · HTTP 80 from Anywhere · HTTPS 443 from Anywhere | 80 for Let's Encrypt + redirect, 443 for users. **No 8080**: the API is not public |
| `taskmanager-db` | PostgreSQL 5432 from **source = the `taskmanager-web` group** | only our server can reach the database |

The pipeline also needs SSH (step 8). GitHub's runners have changing IPs, so for this course allow 22 from
Anywhere **with key-only login** (Amazon Linux has no passwords), or deploy without SSH using AWS Systems Manager (see the notes).

## 3. The database: RDS PostgreSQL (10 min, then ~10 min waiting)

**RDS → Create database**: Standard create · PostgreSQL 17 · template **Free tier** (or Sandbox) · identifier `taskmanager-db` ·
master username `taskapp` · a strong password 📝 · instance `db.t4g.micro` · 20 GB gp3 · **Public access: No** ·
VPC security group: `taskmanager-db` (remove `default`) · Additional configuration → Initial database name: `taskdb` ·
backups 1 day · no Multi-AZ.

When it's **Available**: Connectivity & security → **Endpoint** 📝 → `DB_URL=jdbc:postgresql://<endpoint>:5432/taskdb`

## 4. The server: EC2 (10 min)

**EC2 → Launch instance**: name `taskmanager` · **Amazon Linux 2023** · instance type **t3.small** (2 GB; 1 GB is too small
for Spring Boot + the embedding model) · key pair `taskmanager-key` · security group `taskmanager-web` ·
storage 20 GB gp3 · **Advanced details → User data**: paste `deploy/server-setup.sh`.

Then **Elastic IPs → Allocate → Associate** with the instance, so the address survives stop/start. 📝 `EC2_HOST`

```bash
ssh -i ~/.ssh/taskmanager-key.pem ec2-user@<EC2_HOST>
docker version && docker compose version      # if "command not found": wait 2 min (user data still running)
free -h                                       # Swap: 2.0Gi
```

## 5. A domain name → the server (5 min, then up to 30 min DNS)

HTTPS needs a NAME. Options: a domain you own (Route 53 or any registrar), or a free subdomain (e.g. DuckDNS).
Create an **A record**: `tasks.yourdomain.com → <EC2_HOST>`. 📝 `DOMAIN`
```bash
nslookup tasks.yourdomain.com      # must answer with your Elastic IP before step 7
```

## 6. Can the server pull the images? (3 min)

The pipeline pushes `ghcr.io/<owner>/task-manager-api` and `-web`. Either make both packages **public**
(GitHub → your profile → Packages → package → Package settings → Change visibility), or log in once on the server
with a token that can only read packages:
```bash
echo <classic token with read:packages> | docker login ghcr.io -u <github-user> --password-stdin
```

## 7. The secrets file on the server + the first deploy by hand (10 min)

On your laptop (from the repo):
```bash
scp -i ~/.ssh/taskmanager-key.pem deploy/compose.prod.yaml deploy/Caddyfile deploy/deploy.sh deploy/env.production.example \
    ec2-user@<EC2_HOST>:/opt/taskmanager/
```
On the server:
```bash
cd /opt/taskmanager
cp env.production.example .env && nano .env     # fill in every value (Ctrl+O, Enter, Ctrl+X)
chmod 600 .env                                  # only ec2-user can read it
./deploy.sh latest                              # pulls, starts, waits for https://<DOMAIN>/actuator/health
```
Open `https://<DOMAIN>`: the padlock, the tasks, "Suggest" works. 🎉

## 8. Let the pipeline deploy (10 min)

GitHub repo → **Settings → Environments → New environment `production`**:

| Kind | Name | Value |
|---|---|---|
| Secret | `EC2_SSH_KEY` | the whole content of `taskmanager-key.pem` (including the BEGIN/END lines) |
| Variable | `EC2_HOST` | the Elastic IP |
| Variable | `DOMAIN` | `tasks.yourdomain.com` |

Push a commit to `main`. The run shows 4 jobs: tests → images → **Deploy to AWS** → the environment URL.
Optional: Environments → production → **Required reviewers** = a human clicks "Approve" before each deployment.

## 9. Saving money

| Not using it for a while | Done with it |
|---|---|
| EC2: Stop instance · RDS: Stop (restarts by itself after 7 days) | Terminate EC2 · delete RDS (skip final snapshot) · **release the Elastic IP** · delete the security groups |

An Elastic IP and a public IPv4 address cost a little every hour, attached or not.

When something fails: `TROUBLESHOOTING.md`.
