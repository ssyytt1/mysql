package com.example.messagewall;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Random;

@Controller
public class MessageController {

    private final MessageRepository repo;
    private final Random random = new Random();
    private Long lastShownId = null;

    public MessageController(MessageRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Message> all = repo.findAll();
        if (!all.isEmpty()) {
            List<Message> candidates = all.size() == 1 ? all
                    : all.stream().filter(m -> !m.getId().equals(lastShownId)).toList();
            Message picked = candidates.get(random.nextInt(candidates.size()));
            lastShownId = picked.getId();
            model.addAttribute("randomMessage", picked);
        }
        return "index";
    }

    @PostMapping("/messages")
    public String postMessage(@RequestParam String content) {
        if (content != null && !content.isBlank()) {
            Message msg = new Message();
            msg.setContent(content.trim());
            repo.save(msg);
        }
        return "redirect:/";
    }
}
