import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class Snake extends JPanel implements ActionListener {
//Spielfeld-Einstellungen
    private static final int GRID_SIZE = 20; //Größe eines Feldes in Pixeln
    private static final int GRID_WiDTH = 25; //Anzahl Felder horizontal
    private static final int GRID_HEIGHT = 20; //Anzahl Felder vertikal

    //Spielgeschwindigkeit (je kleiner, desto schneller)
    private static final int DELAY = 150; //Millisekunden zwischen Bewegungen

    //Schlange als Liste von Positionen
    private ArrayList<Point> snake;

    //aktuelle Bewegungsrichtung
    private String direction;

    //Position des Futters
    private Point food;

    //Timer für automatische Bewegung
    private Timer timer;

    //Spielstatus
    private boolean gameRunning;

    //Zufallsgenerator für Futter-Position
    private Random random;

    //Konstruktor - wird beim Start aufgerufen
    public Snake() {
        random = new Random();

        //Panel-Einstellungen
        setPreferredSize(new Dimension(GRID_WiDTH * GRID_SIZE, GRID_HEIGHT * GRID_SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);

        //Tastatureingaben registrieren
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        //Spiel initialisieren
        initGame();

        //Timer starten (bewegt die Schlange automatisch
        timer = new Timer(DELAY, this);
        timer.start();
    }
    //Spiel initialisieren/zurücksetzen
    private void initGame() {
        snake = new ArrayList<>();

        //Schlange in der Mitte starten (nur Kopf)
        snake.add(new Point(GRID_WiDTH / 2, GRID_HEIGHT / 2));

        //Startrichtung nach rechte
        direction = "RIGHT";

        //Erstes Futter platzieren
        placeFood();

        gameRunning = true;
    }
    //Futter an zufälliger Position platzieren
    private void placeFood() {
        int x = random.nextInt(GRID_WiDTH);
        int y = random.nextInt(GRID_HEIGHT);
        food = new Point(x, y);

        //Wenn Futter auf Schlange liegt, neue Position suchen
        if (snake.contains(food)) {
            placeFood();
        }
    }
    //Tasteneingaben verarbeiten
    private void handleKeyPress(KeyEvent e) {
        int key = e.getKeyCode();

        //Richtung ändern (aber nicht rückwärts)
        if (key == KeyEvent.VK_LEFT && !direction.equals("RIGHT")) {
            direction = "LEFT";
        } else if (key == KeyEvent.VK_RIGHT && !direction.equals("LEFT")) {
            direction = "RIGHT";
        } else if (key == KeyEvent.VK_UP && !direction.equals("DOWN")) {
            direction = "UP";
        } else if (key == KeyEvent.VK_DOWN && !direction.equals("UP")) {
            direction = "DOWN";
        }
        //R-Taste zum Neustarten
        if (key == KeyEvent.VK_R && !gameRunning) {
            initGame();
        }
    }
    //wird vom Timer aufgerufen - bewegt die Schlange
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameRunning) {
            move();
            checkCollisions();
        }
        repaint(); //Bildschirm neu zeichnen
    }
    //Schlange bewegen
    private void move() {
        //Kopf-Position holen
        Point head = snake.get(0);
        Point newHead = new Point(head);

        //Neue Kopf-Position basierend auf Richtung berechnen
        switch (direction) {
            case "LEFT":
                newHead.x--;
                break;
            case "RIGHT":
                newHead.x++;
                break;
            case "UP":
                newHead.y--;
                break;
            case "DOWN":
                newHead.y++;
                break;
        }
        //Neuen Kopf vorne einfügen
        snake.add(0, newHead);

        //Prüfen ob Futter gefressen wurde
        if (newHead.equals(food)) {
            //Schlange wächst (Schwanz nicht entfernen)
            placeFood();
        } else {
            //Schwanz entfernen (Schlange bewegt sich)
            snake.remove(snake.size() - 1);
        }
    }
    //Kollisionen prüfen
    private void checkCollisions() {
        Point head = snake.get(0);

        //Wand-Kollision
        if (head.x < 0 || head.x >= GRID_WiDTH ||
            head.y < 0 || head.y >= GRID_HEIGHT) {
            gameRunning = false;
        }
        //Selbst-Kollision (Kopf trifft Körper)
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                gameRunning = false;
            }
        }
    }
    //Spielfeld zeichnen
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (gameRunning) {
            //Futter zeichnen (rot)
            g.setColor(Color.RED);
            g.fillRect(food.x * GRID_SIZE, food.y * GRID_SIZE, GRID_SIZE, GRID_SIZE);

            //Schlange zeichnen
            for (int i = 0; i < snake.size(); i++) {
                Point p = snake.get(i);

                //Kopf in hellgrün, Körper in grün
                if (i == 0) {
                    g.setColor(Color.GREEN);
                } else {
                    g.setColor(new Color(0, 180, 0));
                }
                g.fillRect(p.x * GRID_SIZE, p.y * GRID_SIZE, GRID_SIZE, GRID_SIZE);

                //Schwarzer Rand für bessere Sichtbarkeit
                g.setColor(Color.BLACK);
                g.drawRect(p.x * GRID_SIZE, p.y * GRID_SIZE, GRID_SIZE, GRID_SIZE);
            }
            //Punktzahl anzeigen
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("Punkte: " + (snake.size() - 1), 10, 20);
        } else {
            //Game Over Bildschirm
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            String msg = "Game Over!";
            FontMetrics metrics = g.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(msg)) / 2;
            g.drawString(msg, x, getHeight() / 2 - 30);

            g.setFont(new Font("Arial", Font.PLAIN, 16));
            msg = "Punkte: " + (snake.size() - 1);
            x = (getWidth() - g.getFontMetrics().stringWidth(msg)) / 2;
            g.drawString(msg, x, getHeight() / 2);

            msg = "Drücke R zum Neustarten";
            x = (getWidth() - g.getFontMetrics().stringWidth(msg)) / 2;
            g.drawString(msg, x, getHeight() / 2 + 30);
        }
    }
    //Hauptmethode - startet das Programm
    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake");
        Snake game = new Snake();

        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}