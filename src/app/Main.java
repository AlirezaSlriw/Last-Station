package app;

import java.util.Scanner;
import station.Result;
import station.StationEngine;

public class Main {

    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        TuiView view = new TuiView(sc, true);

        int maxCount = readPositiveInt(sc, "Maximum number of wagons on the side track (m): ");
        if(maxCount < 0) return;
        int maxWeight = readPositiveInt(sc, "Maximum total weight on the side track (W): ");
        if(maxWeight < 0) return;

        StationEngine engine = new StationEngine(maxCount, maxWeight);
        int kind = TuiView.INFO;
        String lastMessage = "Station ready. Type HELP to see the commands.";
        boolean running = true;

        while(running){
            view.printScreen(engine, kind, lastMessage);
            view.printPrompt();

            if(!sc.hasNextLine()){
                //input ended -> EXIT
                break;
            }
            String line = sc.nextLine().trim();
            if(line.isEmpty()){
                kind = TuiView.INFO;
                lastMessage = "Empty input ignored.";
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0].toUpperCase();
            int expected = expectedArgs(command);

            if(expected < 0){
                lastMessage = engine.recordFailure("Unknown command: " + parts[0]
                        + ". Type HELP to see the commands.").getMessage();
                kind = TuiView.ERROR;
                continue;
            }
            if(parts.length - 1 != expected){
                lastMessage = engine.recordFailure(command + " expects " + expected
                        + " argument(s).").getMessage();
                kind = TuiView.ERROR;
                continue;
            }

            Result result;
            boolean info = false;
            switch(command){
                case "ENQ" -> {
                    int id = parsePositive(parts[1]);
                    int weight = parsePositive(parts[2]);
                    if(id < 0 || weight < 0){
                        result = engine.recordFailure("ENQ arguments must be positive whole numbers.");
                    }
                    else{
                        result = engine.enqueue(id, weight);
                    }
                }
                case "FIND" -> {
                    int id = parsePositive(parts[1]);
                    if(id < 0){
                        result = engine.recordFailure("FIND argument must be a positive whole number.");
                    }
                    else{
                        result = engine.find(id);
                        info = true;
                    }
                }
                case "PUSH" -> result = engine.push();
                case "POP" -> result = engine.pop();
                case "BYPASS" -> result = engine.bypass();
                case "DEQ" -> result = engine.dequeue();
                case "SHOW" -> {
                    view.printFullState(engine);
                    result = Result.ok("Station state refreshed.");
                    info = true;
                }
                case "HELP" -> {
                    view.printHelp();
                    result = Result.ok("Command list displayed above.");
                    info = true;
                }
                case "COMPRESS" -> {
                    view.printReport(engine.compress().getMessage());
                    result = Result.ok("Compression report displayed above.");
                    info = true;
                }
                case "EXIT" -> {
                    running = false;
                    result = Result.ok("Closing the station.");
                    info = true;
                }
                default -> result = engine.recordFailure("Unknown command: " + parts[0] + ".");
            }

            lastMessage = result.getMessage();
            kind = !result.isSuccess() ? TuiView.ERROR : (info ? TuiView.INFO : TuiView.SUCCESS);
        }

        engine.shutdown();
        view.printReport("All wagons released. Station closed.");
    }

    private static int expectedArgs(String command){
        return switch(command){
            case "ENQ" -> 2;
            case "FIND" -> 1;
            case "PUSH", "POP", "BYPASS", "DEQ",
                 "SHOW", "COMPRESS", "HELP", "EXIT" -> 0;
            default -> -1;
        };
    }

    private static int parsePositive(String text){
        try{
            int value = Integer.parseInt(text);
            return value > 0 ? value : -1;
        }
        catch(NumberFormatException e){
            return -1;
        }
    }

    private static int readPositiveInt(Scanner sc, String prompt){
        while(true){
            System.out.print(prompt);
            if(!sc.hasNextLine()){
                return -1;
            }
            int value = parsePositive(sc.nextLine().trim());
            if(value > 0){
                return value;
            }
            System.out.println("Please enter a positive whole number.");
        }
    }
}