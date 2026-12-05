import javax.swing.*;

import javax.swing.border.EmptyBorder;

import java.awt.*;

import java.util.Random;

public class GalacticTrail extends JFrame {

    private final Random random = new Random();

    private final JTextArea log = new JTextArea();

    private final JLabel status = new JLabel();

    private final JProgressBar progress = new JProgressBar(0, 3000);

    private final JComboBox<String> speed = new JComboBox<>(new String[]{
        "Eco", "Cruise", "Warp"
    });

    private final JComboBox<String> ration = new JComboBox<>(new String[]{
        "Light", "Normal", "Generous"
    });

    private final JPanel actions = new JPanel(new GridLayout(0, 3, 8, 8));

    private final String[] crew = new String[4];

    private final int[] health = new int[4];

    private final String[] stations = {
        "Earth Orbital", "Mars Outpost", "Ceres Depot", "Titan Station", "Kuiper Relay", "Deep Space Haven", "Alpha Centauri"
    };

    private String ship;

    private int distance, day, fuel, food, oxygen, parts, credits, hull, station;

    private boolean ended, docked, preparing;

    private int medical, lifeParts, engineParts, probes;

    private String departure;
    private boolean easyMode;

    // Easy mode halves resource costs, rounding up to whole units.
    private int resourceCost(int original) {
        return easyMode ? (original + 1) / 2 : original;
    }
    private String failureCause;
    private final boolean[] sick = new boolean[4];

    public GalacticTrail() {

        super("The Galactic Trail");

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setSize(900, 680);
        setMinimumSize(new Dimension(760, 550));

        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12,12));

        root.setBorder(new EmptyBorder(16,16,16,16));

        root.setBackground(new Color(15,23,42));
        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout(6,8));
        top.setOpaque(false);

        JLabel title = new JLabel("THE GALACTIC TRAIL");

        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        top.add(title, BorderLayout.NORTH);
        status.setForeground(new Color(185,220,245));

        top.add(status, BorderLayout.CENTER);
        progress.setStringPainted(true);
        top.add(progress, BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);

        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);

        log.setFont(new Font("Monospaced", Font.PLAIN, 15));
        log.setBackground(new Color(24,35,55));

        log.setForeground(new Color(220,235,250));
        log.setMargin(new Insets(12,12,12,12));

        root.add(new JScrollPane(log), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8,8));

        JPanel settings = new JPanel();
        settings.add(new JLabel("Flight speed:"));
        settings.add(speed);

        settings.add(new JLabel("Rations:"));
        settings.add(ration);
        bottom.add(settings, BorderLayout.NORTH);

        addAction("Travel one day", this::travel);

        addAction("Rest crew", this::rest);

        addAction("Explore resources", this::explore);

        addAction("Repair ship", this::repair);

        addAction("Trade supplies", this::trade);

        addAction("Crew & route", this::report);

        addAction("New game", () -> newGame());
        bottom.add(actions, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

    }

    private void addAction(String name, Runnable action) {

        JButton button = new JButton(name);
        button.addActionListener(e -> action.run());
        actions.add(button);

    }

    private String ask(String prompt, String fallback) {

        String s = JOptionPane.showInputDialog(this, prompt, fallback);

        return s == null || s.trim().isEmpty() ? fallback : s.trim();

    }

    // ==================================================

    // GAME SETUP

    // ==================================================

    private void newGame() {

        String[] difficulties = {"Easy - half resource consumption", "Hard - original difficulty"};
        int difficulty = JOptionPane.showOptionDialog(this,
            "Choose your expedition difficulty.", "Galactic Trail - Difficulty",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, difficulties, difficulties[0]);
        easyMode = difficulty != 1;
        setTitle("The Galactic Trail - " + (easyMode ? "Easy" : "Hard"));

        ship = ask("Name your spaceship", "Odyssey");

        for (int i=0;i<crew.length;i++) {
            crew[i]=ask("Crew member " + (i+1), "Explorer " + (i+1));
            health[i]=100;
            sick[i]=false;
        }

        String[] roles = {
            "Merchant (extra credits)", "Engineer (extra parts)", "Explorer (extra supplies)"
        };

        int role = JOptionPane.showOptionDialog(this,"Choose your expedition specialty", "New expedition", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,null,roles,roles[0]);

        departure = (String) JOptionPane.showInputDialog(this,"Choose launch window", "Departure", JOptionPane.PLAIN_MESSAGE,null,new String[]{
            "March","April","May","June"
        },"April");

        if(departure==null) departure="April";

        distance=day=station=0;
        fuel=food=oxygen=parts=medical=lifeParts=engineParts=probes=0;

        credits=role==0?1600:role==1?1300:1450;
        hull=100;

        if (role==1) {
            parts=2;
            engineParts=1;
            lifeParts=1;
        }

        if (role==2) {
            fuel=20;
            food=20;
            oxygen=20;
        }

        ended=false;
        failureCause=null;
        docked=true;
        preparing=true;
        speed.setSelectedIndex(1);
        ration.setSelectedIndex(1);
        log.setText("");

        say("Earth Orbital Station. Launch window: "+departure+". Purchase supplies before departure.");
        refresh();

        shop(true);

    }

    // ==================================================

    // PURCHASING SYSTEM

    // ==================================================

    private void shop(boolean initial){

        String[] names={
            "Fuel","Rations","Oxygen","Medical kits","Engine parts","Life support parts","Hull parts","Exploration probes"
        };

        int[] prices={
            3,2,2,25,50,40,35,20
        };

        int[] stock={
            fuel,food,oxygen,medical,engineParts,lifeParts,parts,probes
        };

        // Purchase only the shortfall after counting profession bonuses.
        int[] minimum = new int[names.length];
        if (initial) {
            minimum[0] = Math.max(0, resourceCost(70) - stock[0]);
            minimum[1] = Math.max(0, resourceCost(40) - stock[1]);
            minimum[2] = Math.max(0, resourceCost(40) - stock[2]);
        }

        JSpinner[] quantities=new JSpinner[names.length];

        JPanel panel=new JPanel(new BorderLayout(8,8));
        JPanel rows=new JPanel(new GridLayout(0,4,8,8));

        for(String h:new String[]{
            "Supply","Unit price","Owned","Buy quantity"
        }) rows.add(new JLabel(h));

        JLabel total=new JLabel();
        JButton buy=new JButton(initial?"Purchase and launch":"Purchase supplies");

        Runnable update=()->{
            int cost=0;
            for(int i=0;i<names.length;i++)if(quantities[i]!=null)cost+=(Integer)quantities[i].getValue()*prices[i];
            total.setText("Total: "+cost+" | Credits remaining: "+(credits-cost));
            buy.setEnabled(cost<=credits && (!initial || (fuel+(Integer)quantities[0].getValue()>=resourceCost(70) && food+(Integer)quantities[1].getValue()>=resourceCost(40) && oxygen+(Integer)quantities[2].getValue()>=resourceCost(40))));
        };

        for(int i=0;i<names.length;i++){
            rows.add(new JLabel(names[i]));
            rows.add(new JLabel(""+prices[i]));
            rows.add(new JLabel(""+stock[i]));
            quantities[i]=new JSpinner(new SpinnerNumberModel(minimum[i], minimum[i], 1000, 1));
            // Prevent typed values from bypassing the minimum.
            ((JSpinner.DefaultEditor) quantities[i].getEditor()).getTextField().setEditable(false);
            rows.add(quantities[i]);
            quantities[i].addChangeListener(e->update.run());
        }

        JDialog dialog=new JDialog(this,initial?"Earth outfitting store":"Station market",true);

        JPanel bottom=new JPanel(new GridLayout(0,1));
        bottom.add(total);
        bottom.add(new JLabel(initial?"Minimum launch supplies: " + resourceCost(70) + " fuel, " + resourceCost(40) + " food, " + resourceCost(40) + " oxygen":"Select quantities to purchase."));
        bottom.add(buy);

        buy.addActionListener(e->{
            int cost = 0;
            for (int i = 0; i < names.length; i++) {
                int q = (Integer) quantities[i].getValue();
                if (q < minimum[i]) return;
                cost += q * prices[i];
            }
            if (cost > credits) return;
            for(int i=0;i<names.length;i++){
                int q=(Integer)quantities[i].getValue();stock[i]+=q;credits-=q*prices[i];
            }
            fuel=stock[0];food=stock[1];oxygen=stock[2];medical=stock[3];engineParts=stock[4];lifeParts=stock[5];parts=stock[6];probes=stock[7];preparing=false;say(initial?"Supplies loaded. Expedition cleared for launch!":"Supplies purchased.");refresh();dialog.dispose();
        });

        panel.setBorder(new EmptyBorder(16,16,16,16));
        panel.add(rows);
        panel.add(bottom,BorderLayout.SOUTH);
        dialog.setContentPane(panel);
        update.run();
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

    }

    private void say(String message) {
        log.append(message + "\n\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    private int living(){
        int n=0;
        for(int h:health) if(h>0)n++;
        return n;
    }

    private void refresh(){

        status.setText(
        "<html>" + (easyMode ? "EASY" : "HARD") + " | Day " + day
        + " | Fuel: " + fuel
        + " | Food: " + food
        + " | Oxygen: " + oxygen
        + " | Hull parts: " + parts
        + " | Med: " + medical
        + " | Engine: " + engineParts
        + " | Life support: " + lifeParts
        + " | Probes: " + probes
        + " | Credits: " + credits
        + "<br>Hull: " + hull + "%"
        + " | Crew: " + living() + "/4"
        + " | Location: "
        + (docked ? stations[station] : "Deep space")
        + "</html>"
        );

        progress.setValue(distance);
        progress.setString(distance+" / 3000 SU");

        for(Component c:actions.getComponents()) if(c instanceof JButton) c.setEnabled((!ended && !preparing) || ((JButton)c).getText().equals("New game") || ((JButton)c).getText().equals("Crew & route") || (preparing && ((JButton)c).getText().equals("Trade supplies")));

    }

    private void hurt(int i,int amount){
        if(health[i]<=0)return;
        health[i]=Math.max(0,health[i]-amount);
        if (health[i] == 0) {
            say(crew[i] + " did not survive the expedition.");
            JOptionPane.showMessageDialog(this,
                crew[i] + " has died" + (sick[i] ? " while suffering from space sickness." : ".")
                + "\nRemaining crew: " + living(),
                "Crew memorial", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void consume(boolean resting){

        day++;
        int n=living();
        int r=ration.getSelectedIndex()+1;
        int need=resourceCost(n*r);
        int air=resourceCost(n*2);

        boolean hungry=food<need, lowAir=oxygen<air;
        food=Math.max(0,food-need);
        oxygen=Math.max(0,oxygen-air);

        for(int i=0;i<crew.length;i++) if(health[i]>0){

            if(sick[i])hurt(i,12);
            if(hungry)hurt(i,15);
            if(lowAir)hurt(i,25);
            if(r==1)hurt(i,2);

            if(resting && !hungry && !lowAir && health[i]>0)health[i]=Math.min(100,health[i]+12);

            else if(r==3 && !hungry && !lowAir && health[i]>0)health[i]=Math.min(100,health[i]+2);

        }

        if(hungry)say("Food shortage! Crew health declines.");
        if(lowAir)say("Oxygen shortage! Crew health declines.");

    }

    private String failureReason() {
        if (hull <= 0) return "Ship integrity lost";
        if (living() == 0) return "No surviving crew members";
        if (distance >= 3000) return null;
        if (food <= 0) return "Food supplies exhausted";
        if (oxygen <= 0) return "Oxygen reserves exhausted";
        if (fuel <= 0 && !docked) return "Fuel exhausted in deep space";
        return null;
    }

    private void check() {
        if (ended || preparing) { refresh(); return; }
        failureCause = failureReason();
        if (failureCause != null) {
            ended = true;
            say("GAME OVER: " + failureCause);
            refresh();
            showDeathScreen();
        } else if (distance >= 3000) {
            ended = true;
            say("VICTORY! Welcome to Alpha Centauri. Survivors: " + living()
                + ". Expedition score: " + (living()*500+hull*5+credits+fuel+food+oxygen));
            refresh();
        } else refresh();
    }

    // Dedicated expedition failure screen.
    private void showDeathScreen() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBackground(new Color(24, 35, 55));
        panel.setBorder(new EmptyBorder(24,24,24,24));
        JLabel heading = new JLabel("EXPEDITION LOST", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 28));
        heading.setForeground(new Color(255, 150, 150));
        panel.add(heading);
        for (String line : new String[]{failureCause, "Ship: " + ship,
                "Days survived: " + day, "Distance: " + distance + " / 3000 SU",
                "Surviving crew: " + living() + "/4"}) {
            JLabel label = new JLabel(line, SwingConstants.CENTER);
            label.setForeground(Color.WHITE);
            panel.add(label);
        }
        String[] options = {"Restart expedition", "Exit game", "Review log"};
        int choice = JOptionPane.showOptionDialog(this, panel, "Game over",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice == 0) SwingUtilities.invokeLater(this::newGame);
        else if (choice == 1) dispose();
    }

    // ==================================================

    // TRAVEL SYSTEM

    // ==================================================

    private void travel() {

        if (ended || preparing) return;

        int mode = speed.getSelectedIndex();

        int[] range = {
            80, 120, 180
        };

        int[] cost = {
            8, 14, 24
        };

        int dailyFuel = resourceCost(cost[mode]);

        if (fuel < dailyFuel) {

            say("Not enough fuel. Trade or explore for supplies.");

            return;

        }

        docked = false;

        int next = (station + 1) * 500;

        int moved = Math.min(range[mode], next - distance);

        fuel -= dailyFuel;

        distance += moved;

        consume(false);

        say("Day " + day + ": Traveled " + moved + " SU. Fuel used: " + dailyFuel);

        if (mode == 2) {

            hull = Math.max(0, hull - 3);

            for (int i = 0; i < crew.length; i++) hurt(i, 2);

        }

        if (distance == next) {

            station++;

            docked = true;

            say("Arrived at " + stations[station] + ". Supplies and services available.");

        }
        else if (failureReason() == null && random.nextInt(100) < 65) {

            encounter();

        }

        check();

    }

    private int decision(String title,String story,String... options){
        say(story);
        int c=JOptionPane.showOptionDialog(this,story,title,JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,options,options[0]);
        return c<0?options.length-1:c;
    }

    // ==================================================

    // RANDOM EVENT SYSTEM

    // ==================================================

    private void encounter(){

        int c;
        switch(random.nextInt(9)){

            case 0: c=decision("Solar storm","A solar storm is approaching.","Spend " + resourceCost(10) + " fuel to shelter","Wait one day","Continue through storm");
            if(c==0&&fuel>=resourceCost(10)){
                fuel-=resourceCost(10);
                say("Shelter reached safely.");
            }
            else if(c==1){
                consume(false);
                say("Storm passed.");
            }
            else{
                hull=Math.max(0,hull-15);
                say("Storm damaged hull.");
            }
            break;

            case 1:
                int i = random.nextInt(crew.length);
                while (health[i] == 0) i = random.nextInt(crew.length);
                sick[i] = true;
                c = decision("Space sickness", crew[i] + " is ill.",
                    "Use medical kit", "Rest one day", "Continue");
                if (c == 0 && medical > 0) {
                    medical--;
                    sick[i] = false;
                    health[i] = Math.min(100, health[i] + 20);
                    say("Treatment successful.");
                } else if (c == 1) {
                    consume(true);
                    if (health[i] > 0 && random.nextBoolean()) sick[i] = false;
                } else {
                    if (c == 0) say("No medical kits available.");
                    hurt(i, 20);
                }
                break;

            case 2: c=decision("Engine malfunction","An engine has failed.","Use engine part","Attempt temporary fix","Continue");
            if(c==0&&engineParts>0){
                engineParts--;
                say("Engine restored.");
            }
            else if(c==1){
                consume(false);
                fuel=Math.max(0,fuel-resourceCost(5));
            }
            else fuel=Math.max(0,fuel-resourceCost(12));
            break;

            case 3: c=decision("Abandoned cargo","A cargo pod is drifting nearby.","Send exploration probe","Inspect cargo","Leave");
            if(c==0&&probes>0){
                probes--;
                food+=35;
                say("Recovered rations.");
            }
            else if(c==1){
                consume(false);
                food+=24;
            }
            else say("Cargo left behind.");
            break;

            case 4: c=decision("Life support leak","Oxygen is escaping.","Use life support part","Make temporary repair","Continue");
            if(c==0&&lifeParts>0){
                lifeParts--;
                say("Leak sealed.");
            }
            else if(c==1){
                consume(false);
                oxygen=Math.max(0,oxygen-resourceCost(6));
            }
            else oxygen=Math.max(0,oxygen-resourceCost(16));
            break;

            case 5: c=decision("Distress signal","A freighter requests navigation assistance.","Help for one day","Continue");
            if(c==0){
                consume(false);
                credits+=120;
                say("Received 120 credits.");
            }
            break;

            case 6: asteroid();
            break;

            case 7: c=decision("Wandering trader","A trader offers 40 fuel for 70 credits.","Accept","Decline");
            if(c==0&&credits>=70){
                credits-=70;
                fuel+=40;
                say("Trade completed.");
            }
            else say("No trade made.");
            break;

            case 8: alienEncounter();
            break;

        }

    }

    // ALIEN QUICK-TIME EVENT: keyboard or clickable controls.
    private void alienEncounter() {
        say("An alien vessel requests a timed communication handshake.");
        String[] keys = {"W", "A", "S", "D"};
        String[] sequence = new String[5];
        for (int i = 0; i < sequence.length; i++) sequence[i] = keys[random.nextInt(4)];
        JDialog dialog = new JDialog(this, "Alien contact - quick-time event", true);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBorder(new EmptyBorder(20,20,20,20));
        JLabel prompt = new JLabel("Enter: " + String.join("  ", sequence), SwingConstants.CENTER);
        prompt.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel feedback = new JLabel("Use W A S D or click the buttons.", SwingConstants.CENTER);
        JProgressBar timerBar = new JProgressBar(0, 8000);
        timerBar.setValue(8000);
        timerBar.setStringPainted(true);
        JPanel buttons = new JPanel(new GridLayout(1,4,8,8));
        int[] position = {0};
        boolean[] success = {false};
        long[] deadline = {0};
        Timer timer = new Timer(50, e -> {
            int remaining = (int)Math.max(0, (deadline[0] - System.nanoTime()) / 1000000L);
            timerBar.setValue(remaining);
            timerBar.setString(String.format("%.1f seconds", remaining / 1000.0));
            if (remaining == 0) dialog.dispose();
        });
        for (String key : keys) {
            Runnable input = () -> {
                if (System.nanoTime() >= deadline[0]) { dialog.dispose(); return; }
                if (!key.equals(sequence[position[0]])) {
                    feedback.setText("Incorrect key. Try the current input again.");
                    return;
                }
                position[0]++;
                feedback.setText("Correct: " + position[0] + " / " + sequence.length);
                if (position[0] == sequence.length) { success[0] = true; dialog.dispose(); }
                else prompt.setText("Enter: " + String.join("  ", java.util.Arrays.copyOfRange(sequence, position[0], sequence.length)));
            };
            JButton button = new JButton(key);
            button.addActionListener(e -> input.run());
            buttons.add(button);
            panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed " + key), key);
            panel.getActionMap().put(key, new AbstractAction() {
                public void actionPerformed(java.awt.event.ActionEvent e) { input.run(); }
            });
        }
        JPanel center = new JPanel(new GridLayout(0,1,8,8));
        center.add(prompt); center.add(feedback); center.add(timerBar);
        panel.add(center, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(panel);
        dialog.pack(); dialog.setLocationRelativeTo(this);
        deadline[0] = System.nanoTime() + 8000000000L;
        timer.start();
        dialog.setVisible(true);
        timer.stop();
        if (success[0]) {
            fuel += 30; food += 25; oxygen += 20;
            say("Successful alien contact! Received 30 fuel, 25 rations and 20 oxygen.");
        } else {
            fuel = Math.max(0, fuel - resourceCost(15)); hull = Math.max(0, hull - 15);
            say("Communication timed out. Emergency maneuver cost " + resourceCost(15) + " fuel and 15 hull integrity.");
        }
    }

    private void asteroid(){

        String[] options={
            "Navigate slowly", "Take a detour (" + resourceCost(8) + " fuel)", "Wait one day"
        };

        int choice=JOptionPane.showOptionDialog(this,"An asteroid belt blocks your route.","Asteroid belt",JOptionPane.DEFAULT_OPTION,JOptionPane.WARNING_MESSAGE,null,options,options[0]);

        if(choice==1 && fuel>=resourceCost(8)){
            fuel-=resourceCost(8);
            say("Detour successful.");
        }

        else if(choice==2){
            consume(true);
            say("The asteroid field cleared.");
        }

        else if(random.nextBoolean()){
            hull=Math.max(0,hull-20);
            say("Debris damaged the hull.");
        }
        else say("Safe passage through the asteroid belt.");

    }

    private void rest(){
        if(ended || preparing)return;
        consume(true);
        for (int i = 0; i < crew.length; i++) {
            if (sick[i] && health[i] > 0 && random.nextBoolean()) {
                sick[i] = false;
                say(crew[i] + " recovered from space sickness.");
            }
        }
        say("The crew rested for one day.");
        check();
    }

    // ==================================================

    // RESOURCE EXPLORATION SYSTEM

    // ==================================================

    private void explore() {

        if (ended || preparing) return;

        int choice = JOptionPane.showConfirmDialog(this,
        "Exploring consumes one day of food and oxygen. Continue?",
        "Resource exploration", JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) return;

        consume(false);

        if (failureReason() != null) {
            check();
            return;
        }

        switch (random.nextInt(7)) {

            case 0: fuel += 35;
            say("Recovered 35 fuel units.");
            break;

            case 1: food += 35;
            say("Recovered 35 space rations.");
            break;

            case 2: oxygen += 40;
            say("Recovered 40 oxygen units.");
            break;

            case 3: parts += 2;
            say("Salvaged two hull repair parts.");
            break;

            case 4: credits += 60;
            say("Recovered minerals worth 60 credits.");
            break;

            case 5: medical++;
            say("Recovered one medical kit.");
            break;

            default: say("Exploration found no usable supplies.");

        }

        check();

    }

    private void repair(){
        if(ended || preparing)return;
        if(parts==0){
            say("No repair parts available.");
            return;
        }
        if(hull==100){
            say("Hull is already fully repaired.");
            return;
        }
        parts--;
        hull=Math.min(100,hull+25);
        consume(false);
        say("Used one repair part to restore hull integrity.");
        check();
    }

    // ==================================================

    // TRADING SYSTEM

    // ==================================================

    private void trade() {

        if (ended) return;

        if (preparing) {
            shop(true);
            return;
        }

        if (!docked) {

            JOptionPane.showMessageDialog(this, "You must be docked at a station to trade.");

            return;

        }

        say("Welcome to " + stations[station] + ". Credits: " + credits);

        shop(false);

        refresh();

    }

    private void report(){
        StringBuilder s=new StringBuilder(ship+" crew:\n");
        for(int i=0;i<crew.length;i++)s.append(crew[i]).append(": ").append(health[i]).append("% health").append(sick[i] && health[i]>0 ? " (sick)" : "").append("\n");
        s.append("\nRoute:\n");
        for(int i=0;i<stations.length;i++)s.append(i*500).append(" SU - ").append(stations[i]).append(i<=station?" (visited)":"").append("\n");
        JOptionPane.showMessageDialog(this,s.toString(),"Expedition report",JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
            GalacticTrail game=new GalacticTrail(); game.setVisible(true); game.newGame();
        });
    }

}

