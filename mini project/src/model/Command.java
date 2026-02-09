package model;

public class Command {
    private CommandType type;
    private Integer key;
    private String rawValue;
    private Long ttl;

    public Command(CommandType type) {
        this.type = type;
    }

    public Command(CommandType type, Integer key) {
        this.type = type;
        this.key = key;
    }

    public Command(CommandType type, Integer key, String rawValue) {
        this.type = type;
        this.key = key;
        this.rawValue = rawValue;
    }

    public Command(CommandType type, Integer key, String rawValue, Long ttl) {
        this.type = type;
        this.key = key;
        this.rawValue = rawValue;
        this.ttl = ttl;
    }

    // Getters
    public CommandType getType() { return type; }
    public Integer getKey() { return key; }
    public String getRawValue() { return rawValue; }
    public Long getTtl() { return ttl; }

    @Override
    public String toString() {
        return "Command{" +
                "type=" + type +
                ", key=" + key +
                ", rawValue='" + rawValue + '\'' +
                ", ttl=" + ttl +
                '}';
    }
}