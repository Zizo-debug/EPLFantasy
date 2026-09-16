package com.pl.premier_zone.player;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestTemplate restTemplate;

    @Value("${python.spi}")
    String urlPath;

    // @Autowired
    public PlayerService(PlayerRepository playerRepository, PasswordEncoder passwordEncoder, RestTemplate restTemplate) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.restTemplate = restTemplate;
    }

    public List<Player> getPlayers() {
        return playerRepository.findAll();
    }
    public Map<String, Object> recognizePlayer(byte[] targetImageBytes) {
    List<Player> players = playerRepository.findAll();

    List<Map<String, String>> candidates = new ArrayList<>();
    for (Player player : players) {
        if (player.getImageData() != null) {
            Map<String, String> candidate = new HashMap<>();
            candidate.put("name", player.getName());
            candidate.put("image", Base64.getEncoder().encodeToString(player.getImageData()));
            candidates.add(candidate);
        }
    }

    Map<String, Object> requestBody = new HashMap<>();
    requestBody.put("target_image", Base64.getEncoder().encodeToString(targetImageBytes));
    requestBody.put("candidates", candidates);

    // String pythonServiceUrl = "http://localhost:5001/recognize";
    ResponseEntity<Map> response = restTemplate.postForEntity(urlPath, requestBody, Map.class);

    return response.getBody();
    }
    public List<Player> getPlayersFromTeam(String teamName) {

        return playerRepository.findAll().stream()
                .filter(player -> teamName.equals(player.getTeam()))
                .collect(Collectors.toList());
    }

    public boolean verifyLogin(String name, String rawPassword) {
        Optional<Player> player = playerRepository.findByName(name);
        return player.isPresent() && passwordEncoder.matches(rawPassword, player.get().getPassword());
    }

    public Player registerPlayer(String name, String password, Integer age, byte[] imageData) {

        if (playerRepository.findByName(name).isPresent()) {
            return null; // name already taken
        }

        Player player = new Player(name);
        player.setPassword(passwordEncoder.encode(password));
        player.setAge(age);
        player.setImageData(imageData);

        return playerRepository.save(player);
    }

    public List<Player> getPlayersByName(String searchText) {

        return playerRepository.findAll().stream()
                .filter(player ->
                        player.getName()
                                .toLowerCase()
                                .contains(searchText.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Player> getPlayersByPosition(String searchText) {

        return playerRepository.findAll().stream()
                .filter(player ->
                        player.getPos()
                                .toLowerCase()
                                .contains(searchText.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Player> getPlayersByNation(String searchText) {

        return playerRepository.findAll().stream()
                .filter(player ->
                        player.getNation()
                                .toLowerCase()
                                .contains(searchText.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Player> getPlayersByTeamAndPosition(
            String team,
            String position) {

        return playerRepository.findAll().stream()
                .filter(player ->
                        team.equals(player.getTeam())
                                && position.equals(player.getPos()))
                .collect(Collectors.toList());
    }

    public Player addPlayer(Player player) {

        playerRepository.save(player);

        return player;
    }

    public Player updatePlayer(Player updatedPlayer) {

        Optional<Player> existingPlayer =
                playerRepository.findByName(updatedPlayer.getName());

        if (existingPlayer.isPresent()) {

            Player playerToUpdate = existingPlayer.get();

            playerToUpdate.setName(updatedPlayer.getName());
            playerToUpdate.setTeam(updatedPlayer.getTeam());
            playerToUpdate.setPos(updatedPlayer.getPos());
            playerToUpdate.setNation(updatedPlayer.getNation());

            playerRepository.save(playerToUpdate);

            return playerToUpdate;
        }

        return null;
    }

    @Transactional
    public void deletePlayer(String playerName) {

        playerRepository.deleteByName(playerName);
    }

    public boolean updatePlayerPhoto(String playerName, byte[] imageBytes) {

    Optional<Player> existingPlayer = playerRepository.findByName(playerName);

    if (existingPlayer.isPresent()) {
        Player player = existingPlayer.get();
        player.setImageData(imageBytes);
        playerRepository.save(player);
        return true;
    }

    return false;
}
}