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
}