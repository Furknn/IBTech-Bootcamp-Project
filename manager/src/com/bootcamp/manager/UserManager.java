package com.bootcamp.manager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.bootcamp.entity.User;
import com.bootcamp.utils.PasswordHasher;

public class UserManager extends BaseManager<User> {
    private static UserManager instance = null;

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public User create(User t) {
        try {
            String[] returnId = { "id" };
            PreparedStatement statement = getConnection().prepareStatement(
                    "INSERT INTO \"user\" (username,password) VALUES (?,?)",
                    returnId);
            statement.setString(1, t.getUsername());
            statement.setString(2, PasswordHasher.hash(t.getPassword()));
            int affected = statement.executeUpdate();
            if (affected > 0) {
                ResultSet rs = statement.getGeneratedKeys();
                if (rs.next()) {
                    t.setId(rs.getLong(1));
                }
            } else {
                t = null;
            }
            disconnect();
            return t;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public User update(User t) {
        try {
            PreparedStatement statement = getConnection()
                    .prepareStatement("UPDATE \"user\" SET username=?,password=? WHERE id=?");
            statement.setString(1, t.getUsername());
            // A user loaded from the database already carries the hash
            String password = t.getPassword();
            statement.setString(2, PasswordHasher.isHashed(password) ? password : PasswordHasher.hash(password));
            statement.setLong(3, t.getId());
            int affected = statement.executeUpdate();
            if (affected <= 0) {
                t = null;
            }
            disconnect();
            return t;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public boolean delete(long id) {
        try {
            PreparedStatement statement = getConnection().prepareStatement("DELETE FROM \"user\" WHERE id=?");
            statement.setLong(1, id);
            int affected = statement.executeUpdate();
            disconnect();
            return affected > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

    }

    public User getById(long id) {
        try {
            PreparedStatement statement = getConnection().prepareStatement("SELECT * FROM \"user\" WHERE id=?");
            statement.setLong(1, id);
            ResultSet result = statement.executeQuery();
            User user = parse(result);
            disconnect();
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            ;
            return null;
        }

    }

    public List<User> getAll() {
        try {
            PreparedStatement statement = getConnection().prepareStatement("SELECT * FROM \"user\"");
            ResultSet result = statement.executeQuery();
            List<User> users = parseList(result);
            disconnect();
            return users;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    @Override
    public User parse(ResultSet resultSet) throws SQLException {
        try {
            if (resultSet.isBeforeFirst()) {
                resultSet.next();
            }
            return new User(resultSet.getLong("id"), resultSet.getString("username"), resultSet.getString("password"));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public boolean check(User loggedUser) {
        try {
            PreparedStatement statement = getConnection().prepareStatement("SELECT * FROM \"user\" WHERE username=?");
            statement.setString(1, loggedUser.getUsername());
            ResultSet result = statement.executeQuery();
            User matched = null;
            while (matched == null && result.next()) {
                User user = new User(result.getLong("id"), result.getString("username"), result.getString("password"));
                if (PasswordHasher.verify(loggedUser.getPassword(), user.getPassword())) {
                    matched = user;
                }
            }
            disconnect();
            if (matched != null && !PasswordHasher.isHashed(matched.getPassword())) {
                // Replace the old plain text value on the first successful login
                update(matched);
            }
            return matched != null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
