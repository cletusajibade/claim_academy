package org.claimacademy.hellospringai;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LowLevelController {
    private ChatModel chatModel;

    public LowLevelController(ChatModel chatModel){
        this.chatModel = chatModel;
    }

    @GetMapping("/low-level")
    public String lowLevel(@RequestParam(defaultValue = "What is a JVM") String message){
        return chatModel.call(new Prompt(message))
                .getResult()
                .getOutput()
                .getText();
    }
}
