package chess;

import java.util.Scanner;

public class Menu {
    private Scanner in = new Scanner(System.in);
    private boolean active = true;
    Music music = new Music();
    public void start() {
        active = true;
        while (active) {
            System.out.println(
                        "====================================\n"
                                + "       CHESS MASTER - JAVA OOP\n"
                                + "====================================");
            
            System.out.println(
                "           1. Mulai\n" +
                "           2. Music Player\n"+
                "           3. Keluar"
            );
            System.out.print("\n" + "           Pilihan: ");

            menuSelect(menuChoice());
        }

        
    }

    public int menuChoice() {
        try {
            return Math.max(1, Math.min(3, Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            return 3;
        }
    }

    public void menuSelect(int choice) {
        switch (choice) {
            case 1:
                music.stop();
                new ChessGame().run();
                break;
            
            case 2:
                menuMusicPlayer();
                break;
            
            case 3:
                active = false;
                return;
        
            default:
                break;
        }
    }

    public void menuMusicPlayer() {
        
        System.out.println("Mood Musik: ");
        System.out.println("1. Calm 1 (Miles Edgeworth: Ace Attorney Investigation 2 - Mind Chess ~ Opening Move)");
        System.out.println("2. Calm 2 (Phoenix Wright: Ace Attorney - Court Begins)");
        System.out.println("3. Intense 1 (Miles Edgeworth: Ace Attorney Investigation 2 - Mind Chess ~ Endgame)");
        System.out.println("4. Intense 2 (Super Robot Wars V - Sugoshin ~ The Guardian (JAM Project))");
        System.out.println("5. Hatsune Miku (Deltarune - Cutie Mew Mew Magic (Toby Fox & Camellia))");
        System.out.println("6. No music");
        System.out.print("Pilhan: ");

        int musicChoice = musicChoice();
        

        switch (musicChoice) {
            case 1 -> music.calmPlay1();
            case 2 -> music.calmPlay2();
            case 3 -> music.intensePlay1();
            case 4 -> music.intensePlay2();
            case 5 -> music.mikuPlay();
            case 6 -> music.stop();
            default -> {
            }
        }
    }

    int musicChoice() {
        try {
            return Math.max(1, Math.min(6, Integer.parseInt(in.nextLine().trim())));
        } catch (Exception ignored) {
            return 6;
        }
    }


}
