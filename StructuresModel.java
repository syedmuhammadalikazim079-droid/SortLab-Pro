package sortlab;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static sortlab.Theme.*;

/**
 * Module 3 - Data Structures Module (part 1)
 * Model + operations: items, steps, particles, push/pop/enqueue/dequeue/insert/delete/search/reverse and the physics tick.
 */

abstract class StructuresModel extends JPanel {

    static final int DS_STACK = 0;
    static final int DS_QUEUE = 1;
    static final int DS_LIST = 2;
    static final int DS_STACK_CAP = 8;
    static final int DS_CAP = 7;
    static final String[] DS_NAMES = {"STACK", "QUEUE", "LINKED LIST"};

    final class Item {
        int value;
        double x, y, tx, ty;
        double alpha = 1, talpha = 1;
        double bump, walk, glow, shake;
        double rx = 7, ry = 7;
        boolean hold, carried, rev, found, bad;
        Color color;
        String bubble;
    }

    final class Step {
        int line;
        int ms;
        String msg;
        Color col;
        Runnable run;
    }

    final class Particle {
        double x, y, vx, vy, gy, life, max, size;
        Color c;
        String text;
    }

    final Color[] PAL = {
            new Color(59, 130, 246), new Color(34, 197, 94), new Color(245, 158, 11),
            new Color(168, 85, 247), new Color(236, 72, 153), new Color(20, 184, 166), new Color(239, 118, 68)};

    int kind = DS_STACK;
    final List<List<Item>> models = new ArrayList<>();
    final List<Item> ghosts = new ArrayList<>();
    final ArrayDeque<Step> steps = new ArrayDeque<>();
    final List<Particle> parts = new ArrayList<>();
    final List<String> log = new ArrayList<>();
    final Random rnd = new Random();

    long waitUntil = 0;
    long lastNs = System.nanoTime();
    boolean wasBusy = false;
    boolean inited = false;
    boolean updatingMode = false;
    double clock = 0;
    double smokeTimer = 0;

    String opTitle = "Pick an operation below";
    String[] opLines = new String[0];
    int curLine = -1;
    String status = "Type a value (or leave it empty for a random one) and press an operation button.";
    Color statusColor = GRAY;

    double wellShake, flashRed, bannerT;
    String banner = "";
    Color bannerColor = RED;
    double topPtr, frontPtr, rearPtr, currX, prevX;
    int currIdx = -1, prevIdx = -1;
    int nowServing = 0;
    String clerkBubble;

    JComboBox<String> modeBox;
    JSlider speed;
    javax.swing.JTextField valueField, indexField;
    JPanel indexControl;
    JPanel opsRow;
    final List<RoundedButton> kindButtons = new ArrayList<>();
    final List<RoundedButton> opButtons = new ArrayList<>();
    JPanel canvas;   // a DsCanvas, created in StructuresPanel
    JPanel info;     // a DsInfo, created in StructuresPanel
    Timer timer;
    javax.swing.JTextField styledField(String tip) {
        javax.swing.JTextField f = new javax.swing.JTextField(6);
        f.setPreferredSize(new Dimension(86, 28));
        f.setBackground(PANEL_LIGHT);
        f.setForeground(WHITE);
        f.setCaretColor(WHITE);
        f.setFont(new Font("SansSerif", Font.BOLD, 13));
        f.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER), new EmptyBorder(2, 6, 2, 6)));
        f.setToolTipText(tip);
        return f;
    }

    void syncMode() {
        updatingMode = true;
        modeBox.setSelectedIndex(2);
        updatingMode = false;
    }

    void addOp(String text, Color color, int width, Runnable action) {
        RoundedButton b = new RoundedButton(text, color, false);
        b.setPreferredSize(new Dimension(width, 32));
        b.addActionListener(ignored -> {
            if (!busy()) {
                action.run();
            }
        });
        opButtons.add(b);
        opsRow.add(b);
    }

    void buildOps() {
        opsRow.removeAll();
        opButtons.clear();
        indexControl.setVisible(kind == DS_LIST);
        if (kind == DS_STACK) {
            addOp("PUSH", GREEN, 100, () -> {
                Integer v = readValue();
                if (v != null) {
                    opPush(v);
                }
            });
            addOp("POP", RED, 100, this::opPop);
            addOp("PEEK", GOLD, 100, this::opPeek);
            addOp("IS EMPTY?", TEAL, 110, this::opIsEmpty);
        } else if (kind == DS_QUEUE) {
            addOp("ENQUEUE", GREEN, 112, () -> {
                Integer v = readValue();
                if (v != null) {
                    opEnqueue(v);
                }
            });
            addOp("DEQUEUE", RED, 112, this::opDequeue);
            addOp("PEEK FRONT", GOLD, 120, this::opPeek);
            addOp("IS EMPTY?", TEAL, 110, this::opIsEmpty);
        } else {
            addOp("INSERT HEAD", GREEN, 126, () -> {
                Integer v = readValue();
                if (v != null) {
                    opInsert(v, 0);
                }
            });
            addOp("INSERT TAIL", GREEN, 126, () -> {
                Integer v = readValue();
                if (v != null) {
                    opInsert(v, model().size());
                }
            });
            addOp("INSERT AT", GREEN, 108, () -> {
                Integer idx = readIndex(0, model().size());
                if (idx == null) {
                    return;
                }
                Integer v = readValue();
                if (v != null) {
                    opInsert(v, idx);
                }
            });
            addOp("DELETE HEAD", RED, 126, () -> opDelete(0));
            addOp("DELETE TAIL", RED, 126, () -> opDelete(model().size() - 1));
            addOp("DELETE AT", RED, 108, () -> {
                Integer idx = readIndex(0, model().size() - 1);
                if (idx != null) {
                    opDelete(idx);
                }
            });
            addOp("SEARCH", GOLD, 100, () -> {
                Integer v = readValue();
                if (v != null) {
                    opSearch(v);
                }
            });
            addOp("REVERSE", BLUE_LIGHT, 100, this::opReverse);
        }
        addOp("FILL", BLUE, 80, this::opFill);
        addOp("CLEAR", PURPLE, 84, this::opClear);
        opsRow.revalidate();
        opsRow.repaint();
        setOpsEnabled(!busy());
    }

    void primaryOp() {
        Integer v = readValue();
        if (v == null) {
            return;
        }
        if (kind == DS_STACK) {
            opPush(v);
        } else if (kind == DS_QUEUE) {
            opEnqueue(v);
        } else {
            opInsert(v, model().size());
        }
    }

    void setOpsEnabled(boolean on) {
        for (RoundedButton b : opButtons) {
            b.setEnabled(on);
        }
        for (RoundedButton b : kindButtons) {
            b.setEnabled(on);
        }
        modeBox.setEnabled(on);
    }

    boolean busy() {
        return !steps.isEmpty() || System.currentTimeMillis() < waitUntil;
    }

    Integer readValue() {
        String s = valueField.getText().trim();
        if (s.isEmpty()) {
            return 1 + rnd.nextInt(99);
        }
        try {
            int v = Integer.parseInt(s);
            if (v < 0 || v > 999) {
                throw new NumberFormatException();
            }
            valueField.setText("");
            return v;
        } catch (NumberFormatException e) {
            error("Please type a whole number from 0 to 999 (or leave the box empty for a random one).");
            return null;
        }
    }

    Integer readIndex(int min, int max) {
        if (max < min) {
            error("The list is empty, so there is no position to use.");
            return null;
        }
        String s = indexField.getText().trim();
        try {
            int v = Integer.parseInt(s);
            if (v < min || v > max) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            error("Type a position between " + min + " and " + max + " in the INDEX box.");
            return null;
        }
    }

    void error(String text) {
        status = text;
        statusColor = RED;
        flashRed = 0.6;
    }

    // ---------- model helpers ----------

    List<Item> model() {
        return models.get(kind);
    }

    int cap() {
        return kind == DS_STACK ? DS_STACK_CAP : DS_CAP;
    }

    Item newItem(int v) {
        Item it = new Item();
        it.value = v;
        it.color = PAL[v % PAL.length];
        return it;
    }

    void selectKind(int k) {
        kind = k;
        ghosts.clear();
        steps.clear();
        parts.clear();
        currIdx = -1;
        prevIdx = -1;
        curLine = -1;
        opLines = new String[0];
        opTitle = "Pick an operation below";
        status = "Type a value (or leave it empty for a random one) and press an operation button.";
        statusColor = GRAY;
        for (int i = 0; i < kindButtons.size(); i++) {
            kindButtons.get(i).setActive(i == k);
        }
        buildOps();
        snapLayout();
        info.repaint();
    }

    void init() {
        inited = true;
        int saved = kind;
        int[][] seeds = {{12, 47, 23}, {31, 8, 56}, {14, 29, 61, 7}};
        for (int k = 0; k < 3; k++) {
            kind = k;
            models.get(k).clear();
            for (int v : seeds[k]) {
                models.get(k).add(newItem(v));
            }
            snapLayout();
        }
        kind = saved;
        nowServing = 5;
        topPtr = slotY(2);
    }

    /** Put every item of the current structure exactly on its slot (no animation). */
    void snapLayout() {
        layoutItems();
        for (Item it : model()) {
            it.x = it.tx;
            it.y = it.ty;
        }
    }

    void layoutItems() {
        if (canvas == null || canvas.getWidth() < 10) {
            return;
        }
        List<Item> m = model();
        for (int i = 0; i < m.size(); i++) {
            Item it = m.get(i);
            if (it.hold) {
                continue;
            }
            if (kind == DS_STACK) {
                it.tx = stackX();
                it.ty = slotY(i);
            } else if (kind == DS_QUEUE) {
                it.tx = queueX(i);
                it.ty = floorY();
            } else {
                it.tx = wagonX(i);
                it.ty = railY();
            }
        }
    }

    // ---------- geometry ----------

    int cw() {
        return canvas.getWidth();
    }

    int ch() {
        return canvas.getHeight();
    }

    // stack
    double plateH() {
        return Math.max(14, Math.min(30, ch() * 0.56 / DS_STACK_CAP));
    }

    double stackX() {
        return cw() * 0.46;
    }

    double wellBottom() {
        return ch() * 0.80;
    }

    double slotY(int i) {
        return wellBottom() - plateH() * (i + 0.5) - 8;
    }

    double wellTop() {
        return wellBottom() - plateH() * DS_STACK_CAP - 16;
    }

    double trayX() {
        return cw() * 0.86;
    }

    double trayY() {
        return ch() * 0.30;
    }

    double servedX() {
        return cw() * 0.11;
    }

    double servedY() {
        return ch() * 0.42;
    }

    // queue
    double floorY() {
        return ch() * 0.72;
    }

    double serviceX() {
        return 262;
    }

    double queueX(int i) {
        double sp = Math.min(120, (cw() - 350 - 70) / (double) (DS_CAP - 1));
        return 350 + i * sp;
    }

    double queueSpacing() {
        return Math.min(120, (cw() - 350 - 70) / (double) (DS_CAP - 1));
    }

    // list
    double railY() {
        return ch() * 0.70;
    }

    double wagonSpacing() {
        return Math.min(150, (cw() - 290 - 70) / 7.0);
    }

    double wagonW() {
        return Math.min(98, wagonSpacing() * 0.68);
    }

    double wagonX(int i) {
        return 290 + i * wagonSpacing();
    }

    // ---------- step engine ----------

    void S(int line, int ms, String msg, Color col, Runnable run) {
        Step s = new Step();
        s.line = line;
        s.ms = ms;
        s.msg = msg;
        s.col = col;
        s.run = run;
        steps.add(s);
    }

    void begin(String key, String title) {
        opTitle = title;
        opLines = pseudo(key);
        curLine = -1;
        currIdx = -1;
        prevIdx = -1;
    }

    void say(String msg, Color col) {
        status = msg;
        statusColor = col == null ? GRAY : col;
        log.add(msg);
        while (log.size() > 40) {
            log.remove(0);
        }
    }

    void banner(String text, Color color) {
        banner = text;
        bannerColor = color;
        bannerT = 1.6;
    }

    void puff(double x, double y, Color c, int n) {
        for (int i = 0; i < n; i++) {
            Particle p = new Particle();
            p.x = x + (rnd.nextDouble() - 0.5) * 40;
            p.y = y;
            p.vx = (rnd.nextDouble() - 0.5) * 140;
            p.vy = -30 - rnd.nextDouble() * 70;
            p.gy = 160;
            p.life = p.max = 0.6 + rnd.nextDouble() * 0.4;
            p.size = 2 + rnd.nextDouble() * 3;
            p.c = c;
            parts.add(p);
        }
    }

    void confetti(double x, double y) {
        for (int i = 0; i < 28; i++) {
            Particle p = new Particle();
            p.x = x;
            p.y = y;
            p.vx = (rnd.nextDouble() - 0.5) * 360;
            p.vy = -120 - rnd.nextDouble() * 260;
            p.gy = 420;
            p.life = p.max = 1.0 + rnd.nextDouble() * 0.8;
            p.size = 3 + rnd.nextDouble() * 3;
            p.c = PAL[rnd.nextInt(PAL.length)];
            parts.add(p);
        }
    }

    void floatText(String text, double x, double y, Color c) {
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.vy = -38;
        p.life = p.max = 1.5;
        p.c = c;
        p.text = text;
        parts.add(p);
    }

    // ---------- pseudocode ----------

    String[] pseudo(String key) {
        switch (key) {
            case "push":
                return new String[]{"push(x):", "  if top == CAP-1: OVERFLOW", "  top = top + 1", "  items[top] = x"};
            case "pop":
                return new String[]{"pop():", "  if top == -1: UNDERFLOW", "  x = items[top]", "  top = top - 1", "  return x"};
            case "peekS":
                return new String[]{"peek():", "  if top == -1: UNDERFLOW", "  return items[top]"};
            case "emptyS":
                return new String[]{"isEmpty():", "  return top == -1"};
            case "enqueue":
                return new String[]{"enqueue(x):", "  if rear == CAP-1: OVERFLOW", "  rear = rear + 1", "  items[rear] = x"};
            case "dequeue":
                return new String[]{"dequeue():", "  if front > rear: UNDERFLOW", "  x = items[front]", "  front = front + 1", "  return x"};
            case "peekQ":
                return new String[]{"peekFront():", "  if front > rear: UNDERFLOW", "  return items[front]"};
            case "emptyQ":
                return new String[]{"isEmpty():", "  return front > rear"};
            case "insertHead":
                return new String[]{"insertHead(x):", "  node = new Node(x)", "  node.next = head", "  head = node"};
            case "insertTail":
                return new String[]{"insertTail(x):", "  node = new Node(x)", "  if head == null: head = node; return",
                        "  cur = head", "  while cur.next != null: cur = cur.next", "  cur.next = node"};
            case "insertAt":
                return new String[]{"insertAt(i, x):", "  node = new Node(x)", "  cur = head",
                        "  repeat i-1 times: cur = cur.next", "  node.next = cur.next", "  cur.next = node"};
            case "deleteHead":
                return new String[]{"deleteHead():", "  if head == null: UNDERFLOW", "  victim = head", "  head = head.next", "  free(victim)"};
            case "deleteTail":
                return new String[]{"deleteTail():", "  if head == null: UNDERFLOW", "  if head.next == null: head = null",
                        "  cur = head", "  while cur.next.next != null: cur = cur.next", "  free(cur.next); cur.next = null"};
            case "deleteAt":
                return new String[]{"deleteAt(i):", "  if head == null: UNDERFLOW", "  cur = head; repeat i-1 times: cur = cur.next",
                        "  victim = cur.next", "  cur.next = victim.next", "  free(victim)"};
            case "search":
                return new String[]{"search(x):", "  cur = head", "  while cur != null:", "    if cur.value == x: return index",
                        "    cur = cur.next", "  return -1   // not found"};
            case "reverse":
                return new String[]{"reverse():", "  prev = null; cur = head", "  while cur != null:", "    next = cur.next",
                        "    cur.next = prev", "    prev = cur; cur = next", "  head = prev"};
            case "clear":
                return kind == DS_STACK ? new String[]{"clear():", "  top = -1   // forget every plate"}
                        : kind == DS_QUEUE ? new String[]{"clear():", "  front = 0; rear = -1"}
                        : new String[]{"clear():", "  head = null   // wagons are freed"};
            default:
                return new String[]{"fill():", "  repeat: add a random value"};
        }
    }

    String[][] complexity() {
        if (kind == DS_STACK) {
            return new String[][]{{"push", "O(1)"}, {"pop", "O(1)"}, {"peek", "O(1)"}, {"isEmpty", "O(1)"}, {"search", "O(n)"}};
        }
        if (kind == DS_QUEUE) {
            return new String[][]{{"enqueue", "O(1)"}, {"dequeue", "O(1)"}, {"peek front", "O(1)"}, {"isEmpty", "O(1)"}, {"search", "O(n)"}};
        }
        return new String[][]{{"insert / delete head", "O(1)"}, {"insert / delete tail", "O(n)"}, {"insert / delete at i", "O(n)"},
                {"search", "O(n)"}, {"reverse", "O(n)"}};
    }

    Color kindColor() {
        return kind == DS_STACK ? ORANGE : (kind == DS_QUEUE ? TEAL : PURPLE);
    }

    // =====================================================
    // OPERATIONS
    // =====================================================

    // ---- stack: plates in a dispenser ----

    void opPush(int v) {
        begin("push", "push(" + v + ")");
        List<Item> m = model();
        Item it = newItem(v);
        int idx = m.size();
        boolean full = idx >= DS_STACK_CAP;
        S(0, 500, "Take a clean plate numbered " + v + " from the rack.", GRAY, () -> {
            it.x = trayX();
            it.y = trayY();
            it.tx = it.x;
            it.ty = it.y;
            it.alpha = 0;
            it.hold = true;
            it.rx = 9;
            it.ry = 4.5;
            ghosts.add(it);
        });
        S(1, 450, full ? "top == CAP-1: there is no room left!" : "Is there room? top = " + (idx - 1) + " < " + (DS_STACK_CAP - 1) + "  yes", full ? RED : GRAY, null);
        if (full) {
            S(1, 750, null, null, () -> {
                it.tx = stackX();
                it.ty = wellTop() - 60;
            });
            S(1, 900, "STACK OVERFLOW - the dispenser is full, so the plate is rejected.", RED, () -> {
                wellShake = 1;
                flashRed = 1;
                it.shake = 1;
                banner("STACK OVERFLOW", RED);
            });
            S(1, 600, null, null, () -> {
                it.tx = cw() + 90;
                it.ty = trayY() - 40;
                it.talpha = 0;
            });
            S(1, 50, null, null, () -> ghosts.remove(it));
            return;
        }
        S(1, 750, "Carry it over the dispenser.", GRAY, () -> {
            it.tx = stackX();
            it.ty = wellTop() - 50;
        });
        S(2, 650, "top = top + 1  ->  " + idx, BLUE_LIGHT, () -> {
            ghosts.remove(it);
            it.hold = false;
            it.rx = 7;
            it.ry = 7;
            m.add(it);
        });
        S(3, 500, "items[top] = " + v + "  - the plate settles on the pile.", GREEN, () -> {
            it.bump = 1;
            puff(stackX(), slotY(idx) + plateH() / 2, new Color(226, 232, 240), 10);
        });
    }

    void opPop() {
        begin("pop", "pop()");
        List<Item> m = model();
        if (m.isEmpty()) {
            S(1, 900, "top == -1: the dispenser is empty - UNDERFLOW.", RED, () -> {
                wellShake = 1;
                flashRed = 1;
                banner("STACK UNDERFLOW", RED);
            });
            return;
        }
        Item it = m.get(m.size() - 1);
        int idx = m.size() - 1;
        S(1, 450, "Not empty: top = " + idx + "  ok", GRAY, null);
        S(2, 750, "Only the TOP plate can be reached: x = items[top] = " + it.value, GOLD, () -> {
            it.glow = 1;
            it.hold = true;
            it.rx = 8;
            it.ry = 5;
            it.tx = stackX();
            it.ty = wellTop() - 55;
        });
        S(3, 500, "top = top - 1  ->  " + (idx - 1), BLUE_LIGHT, () -> {
            m.remove(it);
            ghosts.add(it);
        });
        S(4, 950, "return " + it.value + "  - the plate goes to the customer.", GREEN, () -> {
            it.tx = servedX();
            it.ty = servedY();
            floatText("served " + it.value, servedX(), servedY() - 30, GREEN);
        });
        S(4, 450, null, null, () -> it.talpha = 0);
        S(4, 50, null, null, () -> ghosts.remove(it));
    }

    // ---- queue: people at a service window ----

    void opEnqueue(int v) {
        begin("enqueue", "enqueue(" + v + ")");
        List<Item> m = model();
        Item it = newItem(v);
        int idx = m.size();
        boolean full = idx >= DS_CAP;
        S(0, 650, "A customer holding ticket #" + v + " arrives at the door.", GRAY, () -> {
            it.x = cw() + 60;
            it.y = floorY();
            it.tx = it.x;
            it.ty = it.y;
            it.hold = true;
            ghosts.add(it);
        });
        S(1, 700, full ? "rear == CAP-1: the waiting area is full!" : "Room in the waiting area: rear = " + (idx - 1) + "  ok", full ? RED : GRAY, () -> it.tx = cw() - 80);
        if (full) {
            S(1, 1000, "QUEUE OVERFLOW - the rope is closed, nobody else fits.", RED, () -> {
                it.bubble = "Line is full!";
                flashRed = 1;
                banner("QUEUE OVERFLOW", RED);
            });
            S(1, 800, null, null, () -> {
                it.bubble = null;
                it.tx = cw() + 100;
                it.talpha = 0;
            });
            S(1, 50, null, null, () -> ghosts.remove(it));
            return;
        }
        S(2, 500, "rear = rear + 1  ->  " + idx, BLUE_LIGHT, () -> {
            ghosts.remove(it);
            it.hold = false;
            m.add(it);
        });
        S(3, 1000, "items[rear] = " + v + "  - the customer walks to the back of the line.", GREEN, null);
    }

    void opDequeue() {
        begin("dequeue", "dequeue()");
        List<Item> m = model();
        if (m.isEmpty()) {
            S(1, 1000, "front > rear: nobody is waiting - UNDERFLOW.", RED, () -> {
                clerkBubble = "Next! ...nobody?";
                flashRed = 1;
                banner("QUEUE UNDERFLOW", RED);
            });
            S(1, 300, null, null, () -> clerkBubble = null);
            return;
        }
        Item it = m.get(0);
        S(1, 450, "Someone is waiting  ok", GRAY, () -> clerkBubble = "Next, please!");
        S(2, 900, "x = items[front] = " + it.value + "  - the FRONT customer steps up to the window.", GOLD, () -> {
            clerkBubble = null;
            it.glow = 1;
            it.hold = true;
            it.tx = serviceX();
        });
        S(3, 750, "front = front + 1  - everybody steps forward.", BLUE_LIGHT, () -> {
            m.remove(it);
            ghosts.add(it);
            nowServing = it.value;
        });
        S(4, 950, "return " + it.value + "  - served at the window.", GREEN, () -> it.bubble = "Thank you!");
        S(4, 850, null, null, () -> {
            it.bubble = null;
            it.ty = floorY() + 150;
            it.talpha = 0;
        });
        S(4, 50, null, null, () -> ghosts.remove(it));
    }

    // ---- shared by stack and queue ----

    void opPeek() {
        List<Item> m = model();
        boolean stack = kind == DS_STACK;
        begin(stack ? "peekS" : "peekQ", stack ? "peek()" : "peekFront()");
        if (m.isEmpty()) {
            S(1, 900, stack ? "top == -1: nothing to look at - UNDERFLOW." : "Nobody in line - UNDERFLOW.", RED, () -> {
                flashRed = 1;
                banner(stack ? "STACK UNDERFLOW" : "QUEUE UNDERFLOW", RED);
            });
            return;
        }
        Item it = stack ? m.get(m.size() - 1) : m.get(0);
        S(1, 450, "Not empty  ok", GRAY, null);
        S(2, 1100, "return " + it.value + "  - we only LOOK, the " + (stack ? "plate stays on the pile." : "customer keeps waiting."), GOLD, () -> {
            it.glow = 1.4;
            it.bump = 0.7;
            if (!stack) {
                it.bubble = "Next: " + it.value;
            }
        });
        S(2, 100, null, null, () -> it.bubble = null);
    }

    void opIsEmpty() {
        boolean stack = kind == DS_STACK;
        begin(stack ? "emptyS" : "emptyQ", "isEmpty()");
        boolean empty = model().isEmpty();
        S(1, 1000, "isEmpty() = " + empty + (stack ? "  (top = " + (model().size() - 1) + ")"
                : "  (" + model().size() + " waiting)"), empty ? ORANGE : GREEN, () -> {
            if (empty) {
                flashRed = 0.5;
            }
        });
    }

    void opClear() {
        begin("clear", "clear()");
        List<Item> m = model();
        S(1, 900, "Everything is removed at once.", ORANGE, () -> {
            for (Item it : m) {
                it.hold = true;
                it.talpha = 0;
                it.ty = it.y - (kind == DS_QUEUE ? 0 : 70);
                if (kind == DS_QUEUE) {
                    it.tx = it.x - 0;
                    it.ty = it.y + 140;
                }
                ghosts.add(it);
            }
            m.clear();
        });
        S(1, 50, null, null, () -> ghosts.clear());
    }

    void opFill() {
        begin("fill", "fill()");
        List<Item> m = model();
        int add = Math.min(cap() - m.size(), 4);
        if (add <= 0) {
            S(1, 600, "Already full - nothing to add.", ORANGE, null);
            return;
        }
        for (int i = 0; i < add; i++) {
            S(1, 330, i == 0 ? "Adding random values..." : null, GRAY, () -> {
                if (m.size() >= cap()) {
                    return;
                }
                Item it = newItem(1 + rnd.nextInt(99));
                if (kind == DS_STACK) {
                    it.x = trayX();
                    it.y = trayY();
                    it.rx = 9;
                    it.ry = 5;
                } else if (kind == DS_QUEUE) {
                    it.x = cw() + 60;
                    it.y = floorY();
                } else {
                    it.x = wagonX(m.size());
                    it.y = -90;
                    it.carried = true;
                }
                it.alpha = 0;
                m.add(it);
                layoutItems();
            });
        }
        S(1, 700, null, null, () -> {
            for (Item it : m) {
                it.carried = false;
            }
        });
    }

    // ---- linked list: a train of wagons ----

    void walk(List<Item> m, int upTo, int line, String what) {
        for (int i = 0; i <= upTo && i < m.size(); i++) {
            final int k = i;
            S(line, 430, "cur = node " + k + " (value " + m.get(k).value + ")  " + what, GRAY, () -> {
                currIdx = k;
                m.get(k).glow = 0.6;
            });
        }
    }

    void opInsert(int v, int idx) {
        List<Item> m = model();
        int n = m.size();
        String key = idx == 0 ? "insertHead" : (idx == n ? "insertTail" : "insertAt");
        begin(key, idx == 0 ? "insertHead(" + v + ")" : (idx == n ? "insertTail(" + v + ")" : "insertAt(" + idx + ", " + v + ")"));
        if (n >= DS_CAP) {
            S(0, 900, "The track only has room for " + DS_CAP + " wagons in this demo.", RED, () -> {
                banner("LIST FULL", RED);
                flashRed = 1;
            });
            return;
        }
        Item it = newItem(v);
        S(1, 650, "A crane lifts a brand-new wagon: node = new Node(" + v + ")", GRAY, () -> {
            it.x = wagonX(idx);
            it.y = -90;
            it.tx = it.x;
            it.ty = -90;
            it.hold = true;
            it.carried = true;
            it.alpha = 0;
            ghosts.add(it);
        });
        if (idx == 0) {
            S(2, 700, "node.next = head  - the new wagon is coupled to the old first wagon.", BLUE_LIGHT, () -> {
                ghosts.remove(it);
                m.add(0, it);
                it.tx = wagonX(0);
                it.ty = -90;
            });
            S(3, 800, "head = node  - the engine now points at the new wagon.", GREEN, () -> it.hold = false);
        } else if (idx == n) {
            if (n == 0) {
                S(2, 650, "head == null: the list was empty, the new wagon becomes the head.", BLUE_LIGHT, () -> {
                    ghosts.remove(it);
                    m.add(it);
                    it.tx = wagonX(0);
                    it.ty = -90;
                });
                S(5, 800, "head = node", GREEN, () -> it.hold = false);
            } else {
                S(3, 450, "cur = head", GRAY, null);
                walk(m, n - 1, 4, "- cur.next != null, keep walking");
                S(5, 650, "cur.next == null: this is the last wagon. cur.next = node", BLUE_LIGHT, () -> {
                    ghosts.remove(it);
                    m.add(it);
                    it.tx = wagonX(idx);
                    it.ty = -90;
                });
                S(5, 800, "The crane lowers the new wagon and couples it to the end.", GREEN, () -> it.hold = false);
            }
        } else {
            S(2, 450, "cur = head", GRAY, null);
            walk(m, idx - 1, 3, "- walk until we are right before position " + idx);
            S(4, 650, "node.next = cur.next  - the new wagon gets the rest of the train.", BLUE_LIGHT, () -> {
                ghosts.remove(it);
                m.add(idx, it);
                it.tx = wagonX(idx);
                it.ty = -90;
            });
            S(5, 800, "cur.next = node  - the previous wagon now points at the new one.", GREEN, () -> it.hold = false);
        }
        S(5, 450, null, null, () -> {
            it.carried = false;
            it.bump = 1;
            it.rx = 7;
            currIdx = -1;
            puff(it.tx, railY(), new Color(203, 213, 225), 10);
        });
    }

    void opDelete(int idx) {
        List<Item> m = model();
        int n = m.size();
        String key = idx == 0 ? "deleteHead" : (idx == n - 1 ? "deleteTail" : "deleteAt");
        begin(key, idx == 0 ? "deleteHead()" : (idx == n - 1 ? "deleteTail()" : "deleteAt(" + idx + ")"));
        if (n == 0) {
            S(1, 900, "head == null: there is no wagon to remove - UNDERFLOW.", RED, () -> {
                banner("LIST EMPTY", RED);
                flashRed = 1;
            });
            return;
        }
        Item victim = m.get(idx);
        S(1, 450, "The train is not empty  ok", GRAY, null);
        if (idx == 0) {
            S(2, 650, "victim = head  (wagon " + victim.value + ")", RED, () -> {
                victim.bad = true;
                victim.glow = 1;
            });
            S(3, 750, "head = head.next  - the engine now points at the second wagon.", BLUE_LIGHT, () -> {
                victim.carried = true;
                victim.hold = true;
                victim.tx = victim.x;
                victim.ty = -100;
                m.remove(victim);
                ghosts.add(victim);
            });
        } else {
            S(3, 450, "cur = head", GRAY, null);
            walk(m, idx - 1, idx == n - 1 ? 4 : 2, "- stop one wagon before the victim");
            S(idx == n - 1 ? 5 : 3, 650, "victim = cur.next  (wagon " + victim.value + ")", RED, () -> {
                victim.bad = true;
                victim.glow = 1;
            });
            S(idx == n - 1 ? 5 : 4, 750, idx == n - 1 ? "cur.next = null  - the last wagon is uncoupled."
                    : "cur.next = victim.next  - the train re-couples without the wagon.", BLUE_LIGHT, () -> {
                victim.carried = true;
                victim.hold = true;
                victim.tx = victim.x;
                victim.ty = -100;
                m.remove(victim);
                ghosts.add(victim);
            });
        }
        S(idx == 0 ? 4 : 5, 800, "free(victim)  - the crane lifts wagon " + victim.value + " away.", GREEN, () -> {
            victim.talpha = 0;
            currIdx = -1;
        });
        S(5, 50, null, null, () -> ghosts.remove(victim));
    }

    void opSearch(int v) {
        begin("search", "search(" + v + ")");
        List<Item> m = model();
        int n = m.size();
        S(1, 500, "cur = head", GRAY, () -> currIdx = n > 0 ? 0 : -1);
        for (int i = 0; i < n; i++) {
            final int k = i;
            Item it = m.get(i);
            boolean eq = it.value == v;
            S(3, 700, "wagon " + it.value + " == " + v + " ?  " + (eq ? "YES" : "no"), eq ? GREEN : GRAY, () -> {
                currIdx = k;
                it.glow = 0.8;
                if (eq) {
                    it.found = true;
                    confetti(it.x, it.y - 70);
                    banner("FOUND at index " + k, GREEN);
                }
            });
            if (eq) {
                S(3, 1100, "Found " + v + " at index " + k + "  - return " + k, GREEN, null);
                S(3, 100, null, null, () -> {
                    it.found = false;
                    currIdx = -1;
                });
                return;
            }
            if (k < n - 1) {
                S(4, 250, null, null, null);
            }
        }
        S(5, 1000, "cur == null: reached the end of the train - " + v + " is not in the list (return -1).", RED, () -> {
            currIdx = n;
            banner("NOT FOUND", RED);
        });
        S(5, 100, null, null, () -> currIdx = -1);
    }

    void opReverse() {
        begin("reverse", "reverse()");
        List<Item> m = model();
        int n = m.size();
        if (n < 2) {
            S(0, 900, "A train with fewer than two wagons is already reversed.", ORANGE, null);
            return;
        }
        S(1, 650, "prev = null, cur = head", GRAY, () -> {
            prevIdx = -1;
            currIdx = 0;
        });
        for (int i = 0; i < n; i++) {
            final int k = i;
            S(3, 450, "next = cur.next", GRAY, () -> currIdx = k);
            S(4, 700, "cur.next = prev  - wagon " + m.get(k).value + " now points backwards.", BLUE_LIGHT, () -> {
                m.get(k).rev = true;
                m.get(k).bump = 0.6;
            });
            S(5, 450, "prev = cur;  cur = next", GRAY, () -> {
                prevIdx = k;
                currIdx = k + 1 < n ? k + 1 : n;
            });
        }
        S(6, 1100, "head = prev  - the engine now leads the train from the other end.", GREEN, () -> {
            java.util.Collections.reverse(m);
            for (Item it : m) {
                it.rev = false;
                it.rx = 4;
            }
            prevIdx = -1;
            currIdx = -1;
        });
        S(6, 200, null, null, () -> {
            for (Item it : m) {
                it.rx = 7;
            }
        });
    }

    // =====================================================
    // ANIMATION LOOP
    // =====================================================

    void tick() {
        long nowNs = System.nanoTime();
        double dt = Math.min(0.05, (nowNs - lastNs) / 1e9);
        lastNs = nowNs;
        if (canvas.getWidth() < 50) {
            return;
        }
        if (!inited) {
            init();
        }
        clock += dt;
        double mult = 0.4 + (speed.getValue() - 1) * 0.2;

        long ms = System.currentTimeMillis();
        if (!steps.isEmpty() && ms >= waitUntil) {
            Step s = steps.poll();
            curLine = s.line;
            if (s.msg != null) {
                say(s.msg, s.col);
            }
            if (s.run != null) {
                s.run.run();
            }
            waitUntil = ms + (long) (s.ms / mult);
        }
        boolean busyNow = busy();
        if (busyNow != wasBusy) {
            wasBusy = busyNow;
            setOpsEnabled(!busyNow);
            if (!busyNow) {
                curLine = -1;
            }
        }

        layoutItems();
        List<Item> m = model();
        for (Item it : m) {
            phys(it, dt, mult);
        }
        for (Item it : ghosts) {
            phys(it, dt, mult);
        }

        // pointers glide to their targets
        double k = 1 - Math.exp(-9 * dt);
        if (kind == DS_STACK) {
            double target = m.isEmpty() ? wellBottom() - 6 : slotY(m.size() - 1);
            topPtr += (target - topPtr) * k;
        } else if (kind == DS_QUEUE) {
            if (!m.isEmpty()) {
                frontPtr += (m.get(0).tx - frontPtr) * k;
                rearPtr += (m.get(m.size() - 1).tx - rearPtr) * k;
            } else {
                frontPtr += (serviceX() + 90 - frontPtr) * k;
                rearPtr = frontPtr;
            }
        } else {
            currX += (listPointerX(currIdx) - currX) * (1 - Math.exp(-10 * dt));
            prevX += (listPointerX(prevIdx) - prevX) * (1 - Math.exp(-10 * dt));
        }

        wellShake = Math.max(0, wellShake - dt * 1.6);
        flashRed = Math.max(0, flashRed - dt * 1.4);
        bannerT = Math.max(0, bannerT - dt * 0.8);

        // locomotive smoke
        if (kind == DS_LIST) {
            smokeTimer -= dt;
            if (smokeTimer <= 0 && parts.size() < 140) {
                smokeTimer = 0.18;
                Particle p = new Particle();
                p.x = 98;
                p.y = railY() - 96;
                p.vx = 14 + rnd.nextDouble() * 10;
                p.vy = -26 - rnd.nextDouble() * 14;
                p.gy = -4;
                p.life = p.max = 1.8;
                p.size = 6;
                p.c = new Color(210, 218, 228);
                p.text = null;
                p.x += 0;
                smoke.add(p);
            }
        }
        updateParts(parts, dt);
        updateParts(smoke, dt);

        canvas.repaint();
        info.repaint();
    }

    final List<Particle> smoke = new ArrayList<>();

    void updateParts(List<Particle> list, double dt) {
        for (int i = list.size() - 1; i >= 0; i--) {
            Particle p = list.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                list.remove(i);
                continue;
            }
            p.vy += p.gy * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
    }

    void phys(Item it, double dt, double mult) {
        double kx = 1 - Math.exp(-it.rx * mult * dt);
        double ky = 1 - Math.exp(-it.ry * mult * dt);
        it.x += (it.tx - it.x) * kx;
        it.y += (it.ty - it.y) * ky;
        it.alpha += (it.talpha - it.alpha) * (1 - Math.exp(-8 * mult * dt));
        it.bump = Math.max(0, it.bump - dt * 2.5);
        it.glow = Math.max(0, it.glow - dt * 0.5);
        it.shake = Math.max(0, it.shake - dt * 1.2);
        if (Math.abs(it.tx - it.x) > 3 || Math.abs(it.ty - it.y) > 3) {
            it.walk += dt * mult;
        }
    }

    double listPointerX(int idx) {
        List<Item> m = model();
        if (idx < 0) {
            return wagonX(0);
        }
        if (idx >= m.size()) {
            return m.isEmpty() ? wagonX(0) : m.get(m.size() - 1).x + wagonSpacing();
        }
        return m.get(idx).x;
    }

    // =====================================================
    // DRAWING HELPERS
    // =====================================================

    Color a(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    Color mix(Color c1, Color c2, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (c1.getRed() + (c2.getRed() - c1.getRed()) * t),
                (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t),
                (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t));
    }

    void centerText(Graphics2D g, String s, double cx, double cy) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (float) (cx - fm.stringWidth(s) / 2.0), (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0));
    }

    List<String> wrap(String text, FontMetrics fm, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String trial = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(trial) > width && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(trial);
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    void tag(Graphics2D g, String text, double cx, double cy, Color fill, Color fg, int size) {
        g.setFont(new Font("SansSerif", Font.BOLD, size));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(text) + 16;
        int th = size + 9;
        g.setColor(fill);
        g.fillRoundRect((int) (cx - tw / 2.0), (int) (cy - th / 2.0), tw, th, 10, 10);
        g.setColor(fg);
        centerText(g, text, cx, cy);
    }

    void arrow(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float width) {
        g.setColor(c);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double ang = Math.atan2(y2 - y1, x2 - x1);
        double hx = x2 - Math.cos(ang) * 8, hy = y2 - Math.sin(ang) * 8;
        g.draw(new java.awt.geom.Line2D.Double(x1, y1, hx, hy));
        Path2D head = new Path2D.Double();
        head.moveTo(x2, y2);
        head.lineTo(x2 - Math.cos(ang - 0.5) * 12, y2 - Math.sin(ang - 0.5) * 12);
        head.lineTo(x2 - Math.cos(ang + 0.5) * 12, y2 - Math.sin(ang + 0.5) * 12);
        head.closePath();
        g.fill(head);
        g.setStroke(new BasicStroke(1f));
    }

    void paintParts(Graphics2D g, List<Particle> list) {
        for (Particle p : list) {
            double f = p.life / p.max;
            if (p.text != null) {
                g.setFont(new Font("SansSerif", Font.BOLD, 15));
                g.setColor(a(p.c, (int) (255 * Math.min(1, f * 1.6))));
                centerText(g, p.text, p.x, p.y);
            } else if (p.gy < 0) {
                double r = p.size * (1 + (1 - f) * 2.2);
                g.setColor(a(p.c, (int) (110 * f)));
                g.fill(new Ellipse2D.Double(p.x - r, p.y - r, r * 2, r * 2));
            } else {
                g.setColor(a(p.c, (int) (255 * Math.min(1, f * 1.5))));
                g.fill(new Ellipse2D.Double(p.x - p.size / 2, p.y - p.size / 2, p.size, p.size));
            }
        }
    }

    // =====================================================
    // CANVAS
    // =====================================================

}
