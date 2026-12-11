
package devtrack_api.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
            "application", "DevTrack API",
            "status", "running",
            "message", "Welcome to DevTrack"
        );
    }
}
