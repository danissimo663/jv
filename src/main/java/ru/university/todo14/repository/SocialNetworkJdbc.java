package ru.university.todo14.repository;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.university.todo14.model.Photo;
import ru.university.todo14.model.User;
import ru.university.todo14.model.UserSummary;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class SocialNetworkJdbc implements SocialNetworkRepo {
    private final NamedParameterJdbcTemplate jdbc;

    public SocialNetworkJdbc(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public User createUser(User user) {
        jdbc.update("""
                INSERT INTO users (id, name, gender, age, zodiac_sign)
                VALUES (:id, :name, :gender, :age, :zodiacSign)
                """, Map.of("id", user.getId(), "name", user.getName(), "gender", user.getGender(),
                "age", user.getAge(), "zodiacSign", user.getZodiacSign()));
        return user;
    }

    @Override
    public List<UserSummary> getUsers() {
        return jdbc.query("SELECT id, name FROM users ORDER BY created_no",
                (rs, row) -> new UserSummary(rs.getObject("id", UUID.class), rs.getString("name")));
    }

    @Override
    public User findUser(UUID id) {
        var params = Map.of("id", id);
        var users = jdbc.query("""
                SELECT id, name, gender, age, zodiac_sign FROM users WHERE id = :id
                """, params, (rs, row) -> new User(rs.getObject("id", UUID.class),
                rs.getString("name"), rs.getString("gender"), rs.getInt("age"), rs.getString("zodiac_sign")));
        if (users.isEmpty()) {
            return null;
        }
        User user = users.getFirst();
        jdbc.query("""
                SELECT target_id, kind FROM relations WHERE owner_id = :id ORDER BY created_no
                """, params, rs -> {
            UUID target = rs.getObject("target_id", UUID.class);
            if ("BLOCK".equals(rs.getString("kind"))) {
                user.getBlockedUsers().add(target);
            } else {
                user.getSubscriptions().add(target);
            }
        });
        return user;
    }

    @Override
    public void subscribe(User viewer, User target) {
        addRelation(viewer, target, "FOLLOW");
    }

    @Override
    public void block(User viewer, User target) {
        addRelation(viewer, target, "BLOCK");
    }

    private void addRelation(User viewer, User target, String kind) {
        jdbc.update("""
                INSERT INTO relations (owner_id, target_id, kind) VALUES (:owner, :target, :kind)
                """, Map.of("owner", viewer.getId(), "target", target.getId(), "kind", kind));
    }

    @Override
    public boolean unblock(User viewer, User target) {
        return jdbc.update("""
                DELETE FROM relations WHERE owner_id = :owner AND target_id = :target AND kind = 'BLOCK'
                """, Map.of("owner", viewer.getId(), "target", target.getId())) > 0;
    }

    @Override
    public void addPhoto(User owner, String name) {
        jdbc.update("INSERT INTO photos (owner_id, name) VALUES (:owner, :name)",
                Map.of("owner", owner.getId(), "name", name));
    }

    @Override
    public List<Photo> getPhotos(User owner) {
        return jdbc.query("""
                SELECT p.name, COUNT(*) FILTER (WHERE r.liked) AS likes,
                       COUNT(*) FILTER (WHERE NOT r.liked) AS dislikes
                FROM photos p LEFT JOIN ratings r ON r.photo_id = p.id
                WHERE p.owner_id = :owner
                GROUP BY p.id, p.name ORDER BY p.id
                """, Map.of("owner", owner.getId()), (rs, row) ->
                new Photo(rs.getString("name"), rs.getInt("likes"), rs.getInt("dislikes")));
    }

    @Override
    public boolean ratePhoto(User viewer, User target, int photoNumber, boolean like) {
        return jdbc.update("""
                MERGE INTO ratings r
                USING (SELECT id FROM photos WHERE owner_id = :owner ORDER BY id
                       OFFSET :offset ROWS FETCH NEXT 1 ROW ONLY) p
                ON r.photo_id = p.id AND r.voter_id = :voter
                WHEN MATCHED THEN UPDATE SET liked = :liked
                WHEN NOT MATCHED THEN INSERT (photo_id, voter_id, liked) VALUES (p.id, :voter, :liked)
                """, Map.of("owner", target.getId(), "offset", photoNumber - 1,
                "voter", viewer.getId(), "liked", like)) > 0;
    }
}
