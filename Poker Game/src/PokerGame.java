import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PokerGame extends Application {

    enum CardSuit { HEARTS, DIAMONDS, CLUBS, SPADES }
    enum CardNumber { TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE }

    static class SingleCard {
        CardSuit theSuit;
        CardNumber theNumber;
        
        SingleCard(CardSuit s, CardNumber r) {
            this.theSuit = s;
            this.theNumber = r;
        }
        
        String getThePicture() {
            return switch (theSuit) {
                case HEARTS -> "♥";
                case DIAMONDS -> "♦";
                case CLUBS -> "♣";
                case SPADES -> "♠";
            };
        }
        
        String getTheLetter() {
            return switch (theNumber) {
                case TWO -> "2"; case THREE -> "3"; case FOUR -> "4"; case FIVE -> "5";
                case SIX -> "6"; case SEVEN -> "7"; case EIGHT -> "8"; case NINE -> "9";
                case TEN -> "10"; case JACK -> "J"; case QUEEN -> "Q"; case KING -> "K"; case ACE -> "A";
            };
        }
        
        @Override 
        public String toString() {
            return getTheLetter() + getThePicture();
        }
    }

    private List<SingleCard> thePileOfCards = new ArrayList<>();
    private List<SingleCard> myCards = new ArrayList<>();
    private List<SingleCard> computerCards = new ArrayList<>();

    private Label textForComputer;
    private Label textForMe;
    private Label textForTheWinner;
    private Button theButton;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage theWindow) {
        Label theTitle = new Label("Poker Game");
        theTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        textForComputer = new Label("");
        textForComputer.setFont(Font.font("Monospace", 18));

        textForMe = new Label("");
        textForMe.setFont(Font.font("Monospace", 18));

        textForTheWinner = new Label("Press the button to deal!");
        textForTheWinner.setFont(Font.font("Arial", 16));

        theButton = new Button("Deal Cards");
        theButton.setFont(Font.font("Arial", 16));
        theButton.setOnAction(e -> doTheGameStuff());

        VBox theBoxOnTheScreen = new VBox(15);
        theBoxOnTheScreen.setAlignment(Pos.CENTER);
        theBoxOnTheScreen.setPadding(new Insets(20));
        theBoxOnTheScreen.getChildren().addAll(theTitle, textForComputer, textForMe, textForTheWinner, theButton);

        Scene theScene = new Scene(theBoxOnTheScreen, 400, 250);
        theWindow.setTitle("Beginner Poker");
        theWindow.setScene(theScene);
        theWindow.show();
    }

    private void doTheGameStuff() {
        thePileOfCards.clear();
        myCards.clear();
        computerCards.clear();

        for (CardSuit s : CardSuit.values()) {
            for (CardNumber r : CardNumber.values()) {
                thePileOfCards.add(new SingleCard(s, r));
            }
        }

        Collections.shuffle(thePileOfCards, new Random());

        for (int i = 0; i < 5; i++) {
            myCards.add(thePileOfCards.remove(thePileOfCards.size() - 1));
            computerCards.add(thePileOfCards.remove(thePileOfCards.size() - 1));
        }

        textForMe.setText("My Cards:     " + myCards);
        textForComputer.setText("Computer Cards: " + computerCards);

        int myScore = checkWhoHasAMatch(myCards);
        int computerScore = checkWhoHasAMatch(computerCards);

        String myHandName = getTheName(myScore);
        String computerHandName = getTheName(computerScore);

        if (myScore > computerScore) {
            textForTheWinner.setText("I win! I had a " + myHandName + ", Computer had " + computerHandName);
        } else if (computerScore > myScore) {
            textForTheWinner.setText("Computer wins! Computer had a " + computerHandName + ", I had " + myHandName);
        } else {
            textForTheWinner.setText("Its a tie! We both have a " + myHandName);
        }
    }

    private int checkWhoHasAMatch(List<SingleCard> theFiveCards) {
        int[] countingBox = new int[13];

        for (SingleCard oneCard : theFiveCards) {
            CardNumber theRank = oneCard.theNumber;
            int spotInTheBox = theRank.ordinal();
            countingBox[spotInTheBox]++;
        }

        int howManyPairs = 0;
        int howManyThrees = 0;
        int howManyFours = 0;

        for (int theNumberInside : countingBox) {
            if (theNumberInside == 2) {
                howManyPairs++;
            }
            if (theNumberInside == 3) {
                howManyThrees++;
            }
            if (theNumberInside == 4) {
                howManyFours++;
            }
        }

        if (howManyFours == 1) return 5;
        if (howManyThrees == 1 && howManyPairs == 1) return 4;
        if (howManyThrees == 1) return 3;
        if (howManyPairs == 2) return 2;
        if (howManyPairs == 1) return 1;
        return 0;
    }

    private String getTheName(int theScore) {
        return switch (theScore) {
            case 5 -> "Four of a Kind";
            case 4 -> "Full House";
            case 3 -> "Three of a Kind";
            case 2 -> "Two Pair";
            case 1 -> "One Pair";
            default -> "High Card";
        };
    }
}