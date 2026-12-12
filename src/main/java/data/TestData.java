package data;

import utils.ConfigReader;

public class TestData {
    public static final String EMAIL = ConfigReader.get("user.email");
    public static final String PASSWORD = ConfigReader.get("user.password");
}
