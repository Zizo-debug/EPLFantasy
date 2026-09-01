package com.pl.premier_zone.player;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(path = "players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public List<Player> getPlayers(
            @RequestParam(required = false) String team,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String nation) {
        if (team != null && position != null) {
            return playerService.getPlayersByTeamAndPosition(team, position);
        } else if (team != null) {
            return playerService.getPlayersFromTeam(team);
        } else if (name != null) {
            return playerService.getPlayersByName(name);
        } else if (position != null) {
            return playerService.getPlayersByPosition(position);
        } else if (nation != null) {
            return playerService.getPlayersByNation(nation);
        } else {
            return playerService.getPlayers();
        }
    }

    @PostMapping
    public ResponseEntity<Player> addPlayer(@RequestBody Player player) {
        Player createdPlayer = playerService.addPlayer(player);
        return new ResponseEntity<>(createdPlayer, HttpStatus.CREATED);
    }

    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<String> registerPlayer(
            @RequestParam("name") String name,
            @RequestParam("password") String password,
            @RequestParam("age") Integer age,
            @RequestParam("picture") MultipartFile picture
            ) throws IOException
            {

                Player registered = playerService.registerPlayer(name, password, age, picture.getBytes());

                if (registered == null) {
                    return new ResponseEntity<>("Name already taken: " + name, HttpStatus.CONFLICT);
                }

                return new ResponseEntity<>("Registered successfully: " + name, HttpStatus.CREATED);
            }

    @PutMapping
    public ResponseEntity<Player> updatePlayer(@RequestBody Player player) {
        Player resultPlayer = playerService.updatePlayer(player);

        if (resultPlayer != null) {
            return new ResponseEntity<>(resultPlayer, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    @PostMapping(value = "/recognize", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> recognizePlayer(
            @RequestParam("photo") MultipartFile photo
    ) throws IOException {

        Map<String, Object> result = playerService.recognizePlayer(photo.getBytes());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest loginRequest) {

        boolean success = playerService.verifyLogin(loginRequest.getName(), loginRequest.getPassword());

        if (success) {
            return new ResponseEntity<>("Login successful", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Invalid name or password", HttpStatus.UNAUTHORIZED);
        }
    }

    @DeleteMapping("/{playerName}")
    public ResponseEntity<String> deletePlayer(@PathVariable String playerName) {
        playerService.deletePlayer(playerName);
        return new ResponseEntity<>("Player deleted successfully", HttpStatus.OK);
    }

    // ---- Single photo upload ----
    @PostMapping(value = "/{playerName}/photo", consumes = "multipart/form-data")
    public ResponseEntity<String> uploadPlayerPhoto(
            @PathVariable String playerName,
            @RequestParam("photo") MultipartFile photo) throws IOException {

        boolean updated = playerService.updatePlayerPhoto(playerName, photo.getBytes());

        if (updated) {
            return new ResponseEntity<>("Photo uploaded for " + playerName, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Player not found: " + playerName, HttpStatus.NOT_FOUND);
        }
    }

    // ---- Bulk photo upload (multiple files, filename = player name) ----
    @PostMapping(value = "/photos/bulk", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> uploadBulkPhotos(
            @RequestParam("photos") MultipartFile[] photos) throws IOException {

        Map<String, String> results = new HashMap<>();

        for (MultipartFile photo : photos) {
            String filename = photo.getOriginalFilename();
            if (filename == null || !filename.contains("."))
                continue;

            String playerName = filename
                    .substring(0, filename.lastIndexOf('.'))
                    .replace("_", " ");

            boolean updated = playerService.updatePlayerPhoto(playerName, photo.getBytes());
            results.put(playerName, updated ? "uploaded" : "player not found");
        }

        return new ResponseEntity<>(results, HttpStatus.OK);
    }

    // ---- Retrieve photo (auto-detects image format) ----
    @GetMapping("/{playerName}/photo")
    public ResponseEntity<byte[]> getPlayerPhoto(@PathVariable String playerName) {

        Optional<Player> player = playerService.getPlayersByName(playerName).stream().findFirst();

        if (player.isPresent() && player.get().getImageData() != null) {
            byte[] imageBytes = player.get().getImageData();
            String contentType = detectImageContentType(imageBytes);

            return ResponseEntity.ok()
                    .header("Content-Type", contentType)
                    .body(imageBytes);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    private String detectImageContentType(byte[] imageBytes) {
        try {
            String contentType = URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(imageBytes));
            return contentType != null ? contentType : "application/octet-stream";
        } catch (IOException e) {

            return "application/octet-stream";
        }
    }
}
