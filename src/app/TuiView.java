package app;

import java.io.IOException;
import java.util.Scanner;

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
}
