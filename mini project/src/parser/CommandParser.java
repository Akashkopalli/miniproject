package parser;

import model.Command;
import model.CommandType;
import exceptions.InvalidCommandException;
import exceptions.InvalidTTLException;

public class CommandParser {

    public static Command parse(String inputLine) {
        if (inputLine == null || inputLine.trim().isEmpty()) {
            throw new InvalidCommandException("Empty command");
        }

        String[] tokens = inputLine.trim().split("\\s+");
        String commandStr = tokens[0].toUpperCase();

        try {
            CommandType type = CommandType.valueOf(commandStr);

            switch (type) {
                case PUT:
                    return parsePutCommand(tokens);
                case GET:
                    return parseGetCommand(tokens);
                case DELETE:
                    return parseDeleteCommand(tokens);
                case STOP:
                case START:
                case EXIT:
                    return parseSimpleCommand(tokens, type);
                default:
                    throw new InvalidCommandException("Unknown command: " + commandStr);
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Invalid command: " + commandStr);
        }
    }

    private static Command parsePutCommand(String[] tokens) {
     
        if (tokens.length < 3 || tokens.length > 4) {
            throw new InvalidCommandException("PUT command requires 2 or 3 arguments");
        }

        int key = parseInteger(tokens[1], "key");
        String value = tokens[2];

        if (tokens.length == 3) {
            return new Command(CommandType.PUT, key, value);
        } else {
            long ttl = parseLong(tokens[3], "TTL");
            if (ttl <= 0) {
                throw new InvalidTTLException("TTL must be positive: " + ttl);
            }
            return new Command(CommandType.PUT, key, value, ttl);
        }
    }

    private static Command parseGetCommand(String[] tokens) {
        if (tokens.length != 2) {
            throw new InvalidCommandException("GET command requires 1 argument");
        }
        int key = parseInteger(tokens[1], "key");
        return new Command(CommandType.GET, key);
    }

    private static Command parseDeleteCommand(String[] tokens) {
        if (tokens.length != 2) {
            throw new InvalidCommandException("DELETE command requires 1 argument");
        }
        int key = parseInteger(tokens[1], "key");
        return new Command(CommandType.DELETE, key);
    }

    private static Command parseSimpleCommand(String[] tokens, CommandType type) {
        if (tokens.length != 1) {
            throw new InvalidCommandException(type + " command takes no arguments");
        }
        return new Command(type);
    }

    private static int parseInteger(String str, String fieldName) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Invalid " + fieldName + ": " + str);
        }
    }

    private static long parseLong(String str, String fieldName) {
        try {
            return Long.parseLong(str);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Invalid " + fieldName + ": " + str);
        }
    }
}