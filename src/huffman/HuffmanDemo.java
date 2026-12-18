package huffman;

import java.util.Scanner;

public class HuffmanDemo {
    // O(n + k^2)
    public static void main(String[] args){
        String events;
        if (args.length > 0){
            events = args[0];
        }
        else{
            Scanner in = new Scanner(System.in);
            System.out.print("Enter the event string (letters A-F): ");
            events = in.hasNextLine() ? in.nextLine().trim() : "";
        }
        System.out.println(new HuffmanCodec().compress(events));
    }
}