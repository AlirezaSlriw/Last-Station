package app;

import java.io.IOException;
import java.util.Scanner;
import ds.WagonNode;
import station.StationEngine;

public class TuiView {
    public static final int INFO = 0;
    public static final int SUCCESS = 1;
    public static final int ERROR = 2;

    //total width of every screen
    private static final int WIDTH = 64;
    //space between the two borders
    private static final int INNER = WIDTH - 2;
    private static final int BAR_WIDTH = 20;
    private static final String LINE = "-".repeat(WIDTH);

    private static final String RESET  = "\033[0m";
    private static final String BOLD   = "\033[1m";
    private static final String RED    = "\033[31m";
    private static final String GREEN  = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String CYAN   = "\033[36m";

    private final Scanner sc;
    //false: no colors
    private final boolean colorful;

    public TuiView(Scanner sc, boolean colorful){
        this.sc = sc;
        this.colorful = colorful;
    }

    private void clearScreen(){
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        }
        catch (IOException | InterruptedException e){
            System.out.print("\033[H\033[2J\033[3J");
            System.out.flush();
        }
    }

    private String paint(String color, String text){
        return colorful ? color + text + RESET : text;
    }

    private String spaces(int count){
        return " ".repeat(Math.max(0, count));
    }

    private String pad(String text, int width){
        return text + spaces(width - text.length());
    }

    private void printHeader(String title){
        String padded = "  " + title + "  ";
        int barLen = Math.max((WIDTH - padded.length()) / 2, 3);
        String bar = "=".repeat(barLen);
        String header = bar + padded + bar;
        while (header.length() < WIDTH) header += "=";
        System.out.println(paint(BOLD, header));
        System.out.println(LINE);
    }

    public void showMessage(int kind, String text){
        switch(kind){
            case SUCCESS -> System.out.println(paint(GREEN, "[SUCCESS]") + " " + text);
            case ERROR   -> System.out.println(paint(RED, "[ERROR]") + " " + text);
            default      -> System.out.println(paint(CYAN, "[INFO]") + " " + text);
        }
    }

    public void printWelcome(){
        clearScreen();
        printHeader("LAST STATION");
        System.out.println("Set the limits of the side track (stack).");
        System.out.println(LINE);
    }

    public void printPrompt(){
        System.out.print("Command > ");
        System.out.flush();
    }

    private void boxLine(){
        System.out.println("+" + "-".repeat(INNER) + "+");
    }

    //plain is used to measure the padding and shown is the possibly colored text that is printed
    private void boxRow(String plain, String shown){
        System.out.println("|" + shown + spaces(INNER - plain.length()) + "|");
    }

    private void boxRow(String text){
        boxRow(text, text);
    }

    private void sectionTitle(String title, int count){
        String left = " " + title;
        String right = count + " wagon(s) ";
        String gap = spaces(INNER - left.length() - right.length());
        boxRow(left + gap + right, paint(BOLD, left) + gap + right);
    }

    private String wagonText(WagonNode wagon){
        return "[#" + wagon.getId() + "|w" + wagon.getWeight() + "]";
    }

    //One line of wagons starting at head. When the line would overflow it ends with "... +N".
    private String wagonLine(String label, WagonNode head, int total){
        if(head == null){
            return label + "(empty)";
        }
        int limit = INNER - 2;
        int reserve = 12;
        StringBuilder sb = new StringBuilder(label);
        int shown = 0;
        WagonNode current = head;
        while(current != null){
            String piece = (shown == 0 ? "" : " -> ") + wagonText(current);
            boolean last = (shown + 1 == total);
            int needed = sb.length() + piece.length() + (last ? 0 : reserve);
            if(needed > limit && shown > 0){
                break;
            }
            sb.append(piece);
            shown++;
            current = current.getNext();
        }
        if(shown < total){
            sb.append(" ... +").append(total - shown);
        }
        return sb.toString();
    }

    private void barRow(String name, long current, long max){
        int filled = (max <= 0) ? 0 : (int) Math.min(BAR_WIDTH, current * BAR_WIDTH / max);
        if(current > 0 && filled == 0){
            filled = 1;
        }
        String color = (current >= max) ? RED : (current * 10 >= max * 7 ? YELLOW : GREEN);
        String fill = "#".repeat(filled);
        String rest = "-".repeat(BAR_WIDTH - filled);
        String counts = " " + current + " / " + max;

        String plain = "  " + pad(name, 7) + "[" + fill + rest + "]" + counts;
        String shown = "  " + pad(name, 7) + "[" + paint(color, fill) + rest + "]" + counts;
        boxRow(plain, shown);
    }

    public void printScreen(StationEngine engine, int kind, String message){
        clearScreen();
        printHeader("LAST STATION");

        boxLine();
        sectionTitle("INPUT QUEUE (FIFO)", engine.getInputSize());
        boxRow(" " + wagonLine("front > ", engine.getInputHead(), engine.getInputSize()));
        boxLine();
        sectionTitle("SIDE TRACK STACK (LIFO)", engine.getStackSize());
        boxRow(" " + wagonLine("top   > ", engine.getStackTop(), engine.getStackSize()));
        barRow("Wagons", engine.getStackSize(), engine.getMaxCount());
        barRow("Weight", engine.getCurrentWeight(), engine.getMaxWeight());
        boxLine();
        sectionTitle("OUTPUT QUEUE (FIFO)", engine.getOutputSize());
        boxRow(" " + wagonLine("front > ", engine.getOutputHead(), engine.getOutputSize()));
        boxLine();

        int failures = engine.getFailureCount();
        String failText = "Failures (F): " + failures;
        System.out.println(" " + (failures > 0 ? paint(RED, failText) : failText)
                + " | Events recorded: " + engine.getEventLog().length());
        System.out.println(LINE);
        if(message != null && !message.isEmpty()){
            showMessage(kind, message);
            System.out.println(LINE);
        }
    }

    private void pause(){
        System.out.println(LINE);
        System.out.print("Press Enter to return... ");
        if(sc.hasNextLine()){
            sc.nextLine();
        }
    }

    private String describe(WagonNode wagon){
        return (wagon == null) ? "(none)" : "#" + wagon.getId() + " (weight " + wagon.getWeight() + ")";
    }

    private void printSectionTable(String title, WagonNode head, int size){
        System.out.println(paint(BOLD, title) + " - " + size + " wagon(s)");
        if(head == null){
            System.out.println("  (empty)");
            System.out.println();
            return;
        }
        System.out.println("  " + pad("Pos", 5) + "| " + pad("Id", 12) + "| Weight");
        int position = 1;
        WagonNode current = head;
        while(current != null){
            System.out.println("  " + pad(String.valueOf(position), 5) + "| "
                    + pad(String.valueOf(current.getId()), 12) + "| " + current.getWeight());
            current = current.getNext();
            position++;
        }
        System.out.println();
    }

    //full state (SHOW)
    public void printFullState(StationEngine engine){
        clearScreen();
        printHeader("STATION STATE");
        printSectionTable("INPUT QUEUE (front first)", engine.getInputHead(), engine.getInputSize());
        printSectionTable("STACK (top first)", engine.getStackTop(), engine.getStackSize());
        printSectionTable("OUTPUT QUEUE (front first)", engine.getOutputHead(), engine.getOutputSize());

        int weight = engine.getCurrentWeight();
        int count = engine.getStackSize();
        System.out.println(LINE);
        System.out.println("Stack weight : " + weight + " / " + engine.getMaxWeight()
                + "  (remaining " + (engine.getMaxWeight() - weight) + ")");
        System.out.println("Stack wagons : " + count + " / " + engine.getMaxCount()
                + "  (remaining " + (engine.getMaxCount() - count) + ")");
        System.out.println("Top of stack : " + describe(engine.getStackTop()));
        System.out.println("Input front  : " + describe(engine.getInputHead()));
        System.out.println("Output front : " + describe(engine.getOutputHead()));
        pause();
    }

    public void printHelp(){
        clearScreen();
        printHeader("COMMANDS");
        System.out.println(pad("ENQ <id> <weight>", 19) + "- add a new wagon to the end of the input queue");
        System.out.println(pad("PUSH", 19) + "- move the front of the input queue onto the stack");
        System.out.println(pad("POP", 19) + "- move the top of the stack to the output queue");
        System.out.println(pad("BYPASS", 19) + "- send the input front straight to the output queue");
        System.out.println(pad("DEQ", 19) + "- the front wagon of the output queue leaves for good");
        System.out.println(pad("FIND <id>", 19) + "- show the section, position and weight of a wagon");
        System.out.println(pad("SHOW", 19) + "- show the full station state");
        System.out.println(pad("COMPRESS", 19) + "- compress the event log with Huffman coding");
        System.out.println(pad("HELP", 19) + "- show this list");
        System.out.println(pad("EXIT", 19) + "- release all wagons and quit");
        System.out.println(LINE);
        System.out.println("Keywords are not case-sensitive. id and weight must be positive");
        System.out.println("whole numbers. A wagon heavier than W can wait in the input");
        System.out.println("queue but can never be pushed onto the stack.");
        pause();
    }

    public void printReport(String text){
        clearScreen();
        printHeader("REPORT");
        System.out.println(text);
        pause();
    }
}