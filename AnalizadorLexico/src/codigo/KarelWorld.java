package codigo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.net.URL;
import java.util.*;
import java.util.regex.Pattern;

public class KarelWorld extends JFrame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            KarelWorld world = new KarelWorld(20, 20);
            world.setVisible(true);
        });
    }

    private GridPanel gridPanel;
    private CodePanel codePanel;
    private TriplePanel triplePanel;
    private ControlPanel controlPanel;
    private StatusPanel statusPanel;
    private SyntaxValidator syntaxValidator;
    private LevelsManager levelsManager;
    private boolean levelMode = false;

    public KarelWorld(int cols, int rows) {
        super("Karel World - Mapa Expandido");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setLayout(new BorderLayout());
        
        // Inicializar componentes en el orden correcto
        levelsManager = new LevelsManager();
        syntaxValidator = new SyntaxValidator();
        gridPanel = new GridPanel(cols, rows);
        codePanel = new CodePanel();
        triplePanel = new TriplePanel();
        statusPanel = new StatusPanel();
        controlPanel = new ControlPanel();
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Código", codePanel);
        tabbedPane.addTab("Triples", triplePanel);
        
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(gridPanel, BorderLayout.CENTER);
        leftPanel.add(controlPanel, BorderLayout.SOUTH);
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(500, 800));
        rightPanel.add(tabbedPane, BorderLayout.CENTER);
        rightPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        
        pack();
        setLocationRelativeTo(null);
        setSize(1400, 800);
        
        // Inicializar modo después de que todo esté construido
        controlPanel.initializeMode();
    }

    public void runScript(java.util.List<String> commands) {
        CommandExecutor executor = new CommandExecutor(gridPanel, statusPanel);
        executor.executeCommands(commands);
    }

    public void startLevelMode() {
        levelMode = true;
        levelsManager.reset();
        loadCurrentLevel();
        LevelsManager.Level current = levelsManager.getCurrentLevel();
        statusPanel.setLevelStatus(current.getName(), levelsManager.getCurrentLevelNumber(), 
            levelsManager.getTotalLevels());
    }
    
    public void returnToSimpleMode() {
        levelMode = false;
        gridPanel.reset(20, 20);
        statusPanel.setStatus("Modo Simple activado - Mundo 20x20", true);
    }
    
    private void loadCurrentLevel() {
        LevelsManager.Level level = levelsManager.getCurrentLevel();
        if (level != null) {
            gridPanel.loadLevel(level);
        }
    }
    
    public void checkLevelCompletion() {
        if (!levelMode) return;
        
        RobotState robot = gridPanel.getRobot();
        LevelsManager.Level currentLevel = levelsManager.getCurrentLevel();
        LevelsManager.Point goal = currentLevel.getBeeperGoal();
        
        // Verificar si el robot está en la posición del zumbador objetivo
        if (robot.col == goal.x && robot.row == goal.y) {
            if (levelsManager.hasNextLevel()) {
                int completed = levelsManager.getCurrentLevelNumber();
                levelsManager.nextLevel();
                loadCurrentLevel();
                LevelsManager.Level next = levelsManager.getCurrentLevel();
                statusPanel.setStatus("¡Nivel " + completed + " completado! Cargando: " + 
                    next.getName(), true);
                statusPanel.setLevelStatus(next.getName(), levelsManager.getCurrentLevelNumber(), 
                    levelsManager.getTotalLevels());
            } else {
                statusPanel.setStatus("¡Felicidades! Has completado todos los niveles.", true);
                returnToSimpleMode();
            }
        }
    }

    // Clase para validar la sintaxis del código
    static class SyntaxValidator {
        private final Pattern commandPattern;
        private final Set<String> validCommands;
        
        public SyntaxValidator() {
            validCommands = new HashSet<>();
            validCommands.add("avanzar");
            validCommands.add("girar-izquierda");
            validCommands.add("dejar-zumbador");
            validCommands.add("coger-zumbador");
            
            // Patrón para comandos válidos: palabra-clave seguida opcionalmente de un número y terminando con ;
            commandPattern = Pattern.compile("^(avanzar|girar-izquierda|dejar-zumbador|coger-zumbador)\\s*(\\d+)?\\s*;$");
        }
        
        public ValidationResult validate(String code) {
            java.util.List<String> errors = new ArrayList<>();
            java.util.List<String> validLines = new ArrayList<>();
            
            String[] lines = code.split("\n");
            int lineNumber = 1;
            
            for (String line : lines) {
                String trimmedLine = line.trim();
                
                // Saltar líneas vacías o comentarios
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("//")) {
                    lineNumber++;
                    continue;
                }
                
                // Verificar si termina con punto y coma
                if (!trimmedLine.endsWith(";")) {
                    errors.add("Línea " + lineNumber + ": Falta el punto y coma (;) al final");
                    lineNumber++;
                    continue;
                }
                
                // Extraer el comando sin el punto y coma
                String commandPart = trimmedLine.substring(0, trimmedLine.length() - 1).trim();
                String[] parts = commandPart.split("\\s+");
                
                if (parts.length == 0) {
                    errors.add("Línea " + lineNumber + ": Línea vacía");
                    lineNumber++;
                    continue;
                }
                
                String command = parts[0].toLowerCase();
                
                // Verificar si el comando es válido
                if (!validCommands.contains(command)) {
                    // Proporcionar sugerencias para errores comunes
                    String suggestion = "";
                    if (command.equals("girar") || command.equals("izquierda") || command.equals("girar izquierda")) {
                        suggestion = " - Debe ser 'girar-izquierda'";
                    } else if (command.equals("avanza")) {
                        suggestion = " - Debe ser 'avanzar'";
                    } else if (command.equals("dejar") || command.equals("zumbador")) {
                        suggestion = " - Debe ser 'dejar-zumbador'";
                    } else if (command.equals("coger") || command.equals("coger zumbador")) {
                        suggestion = " - Debe ser 'coger-zumbador'";
                    }
                    errors.add("Línea " + lineNumber + ": Comando '" + command + "' no reconocido" + suggestion);
                    lineNumber++;
                    continue;
                }
                
                // Verificar formato del comando
                if (!commandPattern.matcher(trimmedLine.toLowerCase()).matches()) {
                    errors.add("Línea " + lineNumber + ": Formato incorrecto para '" + command + "'");
                    lineNumber++;
                    continue;
                }
                
                // Si hay un número, verificar que sea válido
                if (parts.length > 1) {
                    try {
                        int num = Integer.parseInt(parts[1]);
                        if (num <= 0) {
                            errors.add("Línea " + lineNumber + ": El número debe ser mayor que 0");
                            lineNumber++;
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        errors.add("Línea " + lineNumber + ": '" + parts[1] + "' no es un número válido");
                        lineNumber++;
                        continue;
                    }
                }
                
                // Si llegamos aquí, la línea es válida
                validLines.add(trimmedLine);
                lineNumber++;
            }
            
            return new ValidationResult(errors, validLines);
        }
        
        static class ValidationResult {
            private final java.util.List<String> errors;
            private final java.util.List<String> validLines;
            
            public ValidationResult(java.util.List<String> errors, java.util.List<String> validLines) {
                this.errors = errors;
                this.validLines = validLines;
            }
            
            public boolean isValid() {
                return errors.isEmpty();
            }
            
            public java.util.List<String> getErrors() {
                return errors;
            }
            
            public java.util.List<String> getValidLines() {
                return validLines;
            }
        }
    }

    // Diálogo para mostrar errores de sintaxis
    class SyntaxErrorDialog extends JDialog {
        public SyntaxErrorDialog(JFrame parent, java.util.List<String> errors) {
            super(parent, "Errores de Sintaxis", true);
            setLayout(new BorderLayout());
            setSize(500, 400);
            setLocationRelativeTo(parent);
            
            JTextArea errorArea = new JTextArea();
            errorArea.setEditable(false);
            errorArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            errorArea.setForeground(Color.RED);
            errorArea.setBackground(new Color(255, 240, 240));
            
            StringBuilder errorText = new StringBuilder();
            errorText.append("Se encontraron ").append(errors.size()).append(" error(es):\n\n");
            
            for (String error : errors) {
                errorText.append("• ").append(error).append("\n");
            }
            
            errorArea.setText(errorText.toString());
            
            JScrollPane scrollPane = new JScrollPane(errorArea);
            add(scrollPane, BorderLayout.CENTER);
            
            JButton okButton = new JButton("Aceptar");
            okButton.addActionListener(e -> dispose());
            okButton.setBackground(new Color(70, 130, 180));
            okButton.setForeground(Color.WHITE);
            
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(okButton);
            add(buttonPanel, BorderLayout.SOUTH);
        }
    }

    class CodePanel extends JPanel {
        private JTextArea codeArea;
        
        public CodePanel() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createTitledBorder("Código Karel"));
            
            codeArea = new JTextArea(25, 40);
            codeArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            codeArea.setText("avanzar 5;\ngirar-izquierda;\navanzar 3;\ndejar-zumbador 2;\ngirar-izquierda;\navanzar 4;\ncoger-zumbador;");
            
            add(new JScrollPane(codeArea), BorderLayout.CENTER);
        }
        
        public String getCode() {
            return codeArea.getText();
        }
        
        public void clearCode() {
            codeArea.setText("");
        }
    }

    class TriplePanel extends JPanel {
        private JTextArea tripleArea;
        private java.util.List<String> allTriples = new ArrayList<>();
        
        public TriplePanel() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createTitledBorder("Triples Generados"));
            
            tripleArea = new JTextArea(25, 40);
            tripleArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            tripleArea.setEditable(false);
            
            add(new JScrollPane(tripleArea), BorderLayout.CENTER);
        }
        
        public void setTriples(java.util.List<String> triples) {
            allTriples.addAll(triples);
            updateTriplesDisplay();
        }
        
        public void clearTriples() {
            allTriples.clear();
            tripleArea.setText("");
        }
        
        private void updateTriplesDisplay() {
            StringBuilder sb = new StringBuilder();
            for (String triple : allTriples) {
                sb.append(triple).append("\n");
            }
            tripleArea.setText(sb.toString());
        }
    }

    class ControlPanel extends JPanel {
        private JButton btnRun, btnReset, btnClearWalls, btnWallMode, btnBeeperMode, btnClearBeepers;
        private JButton btnLevels, btnSimpleMode, btnValidate;
        private JLabel coordLabel, levelLabel;
        private int executionCount = 0;
        
        public ControlPanel() {
            setLayout(new GridLayout(3, 4, 5, 5));
            setBorder(BorderFactory.createTitledBorder("Controles del Mundo"));
            
            btnRun = new JButton("Ejecutar");
            btnReset = new JButton("Reiniciar Todo");
            btnClearWalls = new JButton("Limpiar Barreras");
            btnWallMode = new JButton("Poner Barreras");
            btnBeeperMode = new JButton("Poner Zumbadores");
            btnClearBeepers = new JButton("Limpiar Zumbadores");
            btnLevels = new JButton("Modo Niveles");
            btnSimpleMode = new JButton("Modo Simple");
            btnValidate = new JButton("Validar Sintaxis");
            
            coordLabel = new JLabel("Robot: (0,0) Este");
            coordLabel.setHorizontalAlignment(SwingConstants.CENTER);
            coordLabel.setFont(new Font("Arial", Font.BOLD, 12));
            coordLabel.setForeground(Color.BLUE);
            
            levelLabel = new JLabel("Modo: Simple");
            levelLabel.setHorizontalAlignment(SwingConstants.CENTER);
            levelLabel.setFont(new Font("Arial", Font.BOLD, 12));
            levelLabel.setForeground(new Color(0, 100, 0));
            
            // Colores para los botones
            btnRun.setBackground(new Color(60, 179, 113));
            btnRun.setForeground(Color.WHITE);
            btnReset.setBackground(new Color(205, 92, 92));
            btnReset.setForeground(Color.WHITE);
            btnClearWalls.setBackground(new Color(255, 165, 0));
            btnClearWalls.setForeground(Color.WHITE);
            btnWallMode.setBackground(new Color(100, 149, 237));
            btnWallMode.setForeground(Color.WHITE);
            btnBeeperMode.setBackground(new Color(147, 112, 219));
            btnBeeperMode.setForeground(Color.WHITE);
            btnClearBeepers.setBackground(new Color(220, 20, 60));
            btnClearBeepers.setForeground(Color.WHITE);
            btnLevels.setBackground(new Color(75, 0, 130));
            btnLevels.setForeground(Color.WHITE);
            btnSimpleMode.setBackground(new Color(139, 0, 139));
            btnSimpleMode.setForeground(Color.WHITE);
            btnValidate.setBackground(new Color(46, 139, 87));
            btnValidate.setForeground(Color.WHITE);
            
            add(btnRun);
            add(btnReset);
            add(btnClearWalls);
            add(btnClearBeepers);
            add(btnWallMode);
            add(btnBeeperMode);
            add(btnLevels);
            add(btnSimpleMode);
            add(btnValidate);
            add(coordLabel);
            add(levelLabel);
            
            // Timer para actualizar coordenadas
            javax.swing.Timer coordTimer = new javax.swing.Timer(500, e -> updateRobotCoords());
            coordTimer.start();
            
            // Eventos
            btnRun.addActionListener(e -> runCode());
            btnReset.addActionListener(e -> resetWorld());
            btnClearWalls.addActionListener(e -> clearWalls());
            btnWallMode.addActionListener(e -> setWallMode());
            btnBeeperMode.addActionListener(e -> setBeeperMode());
            btnClearBeepers.addActionListener(e -> clearBeepers());
            btnLevels.addActionListener(e -> startLevelMode());
            btnSimpleMode.addActionListener(e -> returnToSimpleMode());
            btnValidate.addActionListener(e -> validateSyntax());
        }
        
        // Método para inicializar el modo después de que todo esté construido
        public void initializeMode() {
            setBeeperMode();
        }
        
        private void updateRobotCoords() {
            RobotState robot = gridPanel.getRobot();
            String dir = "";
            switch (robot.dir) {
                case NORTH: dir = "Norte"; break;
                case EAST: dir = "Este"; break;
                case SOUTH: dir = "Sur"; break;
                case WEST: dir = "Oeste"; break;
            }
            coordLabel.setText(String.format("Robot: (%d,%d) %s", robot.col, robot.row, dir));
            
            // Verificar si se completó el nivel después de cada movimiento
            KarelWorld.this.checkLevelCompletion();
            updateLevelDisplay();
        }
        
        private void updateLevelDisplay() {
            if (KarelWorld.this.levelMode) {
                LevelsManager.Level level = levelsManager.getCurrentLevel();
                levelLabel.setText("Nivel: " + levelsManager.getCurrentLevelNumber() + "/" + 
                    levelsManager.getTotalLevels() + " - " + level.getName());
            } else {
                levelLabel.setText("Modo: Simple");
            }
        }
        
        private void validateSyntax() {
            try {
                String code = codePanel.getCode();
                SyntaxValidator.ValidationResult result = syntaxValidator.validate(code);
                
                if (result.isValid()) {
                    statusPanel.setStatus("✓ Sintaxis válida - Listo para ejecutar", true);
                    JOptionPane.showMessageDialog(KarelWorld.this, 
                        "¡Sintaxis válida!\nNo se encontraron errores.", 
                        "Validación Exitosa", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    statusPanel.setStatus("✗ Errores de sintaxis encontrados", false);
                    new SyntaxErrorDialog(KarelWorld.this, result.getErrors()).setVisible(true);
                }
            } catch (Exception ex) {
                statusPanel.setStatus("Error durante la validación: " + ex.getMessage(), false);
            }
        }
        
        private void runCode() {
            try {
                String code = codePanel.getCode();
                
                // Validar sintaxis antes de ejecutar
                SyntaxValidator.ValidationResult result = syntaxValidator.validate(code);
                if (!result.isValid()) {
                    statusPanel.setStatus("✗ Errores de sintaxis - No se puede ejecutar", false);
                    new SyntaxErrorDialog(KarelWorld.this, result.getErrors()).setVisible(true);
                    return;
                }
                
                // Si la sintaxis es válida, proceder con la ejecución
                java.util.List<String> commands = convertToCommands(result.getValidLines());
                java.util.List<String> triples = generateTriples(result.getValidLines());
                
                executionCount++;
                if (executionCount > 1) {
                    triplePanel.setTriples(Collections.singletonList("-----------------------EJECUCIÓN " + executionCount + "-----------------------"));
                }
                triplePanel.setTriples(triples);
                runScript(commands);
                statusPanel.setStatus("✓ Ejecutado correctamente", true);
                
                codePanel.clearCode();
            } catch (Exception ex) {
                statusPanel.setStatus("✗ Error: " + ex.getMessage(), false);
            }
        }
        
        private void resetWorld() {
            gridPanel.reset(20, 20);
            triplePanel.clearTriples();
            executionCount = 0;
            statusPanel.setStatus("✓ Mundo reiniciado - Robot en (0,0)", true);
        }
        
        private void clearWalls() {
            gridPanel.clearAllWalls();
            statusPanel.setStatus("✓ Todas las barreras eliminadas", true);
        }
        
        private void clearBeepers() {
            gridPanel.clearAllBeepers();
            statusPanel.setStatus("✓ Todos los zumbadores eliminados", true);
        }
        
        private void setWallMode() {
            gridPanel.setWallMode(true);
            // Actualizar colores de botones para mostrar modo activo
            btnWallMode.setBackground(new Color(70, 130, 180));
            btnBeeperMode.setBackground(new Color(147, 112, 219));
            statusPanel.setStatus("✓ Modo BARRERAS activado - Haz clic para colocar/eliminar barreras", true);
        }
        
        private void setBeeperMode() {
            gridPanel.setWallMode(false);
            // Actualizar colores de botones para mostrar modo activo
            btnBeeperMode.setBackground(new Color(123, 104, 238));
            btnWallMode.setBackground(new Color(100, 149, 237));
            statusPanel.setStatus("✓ Modo ZUMBADORES activado - Clic izquierdo: agregar, derecho: quitar", true);
        }
        
        private void startLevelMode() {
            KarelWorld.this.startLevelMode();
            updateLevelDisplay();
        }
        
        private void returnToSimpleMode() {
            KarelWorld.this.returnToSimpleMode();
            updateLevelDisplay();
        }
        
        private java.util.List<String> generateTriples(java.util.List<String> validLines) {
            java.util.List<String> triples = new ArrayList<>();
            int counter = triples.size() + 1;
            
            for (String line : validLines) {
                String clean = line.trim().toLowerCase();
                if (clean.isEmpty() || clean.startsWith("//")) continue;
                
                int repetitions = 1;
                String commandOnly = clean.replace(";", "").trim();
                
                String[] parts = clean.split("\\s+");
                if (parts.length > 1) {
                    try {
                        String lastPart = parts[parts.length - 1].replace(";", "");
                        repetitions = Integer.parseInt(lastPart);
                        commandOnly = clean.substring(0, clean.lastIndexOf(parts[parts.length - 1])).trim().replace(";", "");
                    } catch (NumberFormatException e) {
                        // Si no es número, mantener repetitions = 1
                    }
                }
                
                if (commandOnly.startsWith("avanzar")) {
                    triples.add("(" + counter + ") [AVANZAR, " + repetitions + ", -]");
                    counter++;
                } else if (commandOnly.startsWith("girar-izquierda")) {
                    triples.add("(" + counter + ") [GIRAR_IZQUIERDA, " + repetitions + ", -]");
                    counter++;
                } else if (commandOnly.startsWith("dejar-zumbador")) {
                    triples.add("(" + counter + ") [DEJAR_ZUMBADOR, " + repetitions + ", -]");
                    counter++;
                } else if (commandOnly.startsWith("coger-zumbador")) {
                    triples.add("(" + counter + ") [COGER_ZUMBADOR, " + repetitions + ", -]");
                    counter++;
                }
            }
            
            return triples;
        }
        
        private java.util.List<String> convertToCommands(java.util.List<String> validLines) {
            java.util.List<String> commands = new ArrayList<>();
            
            for (String line : validLines) {
                String clean = line.trim().toLowerCase();
                if (clean.isEmpty() || clean.startsWith("//")) continue;
                
                int repetitions = 1;
                String commandOnly = clean.replace(";", "").trim();
                
                String[] parts = clean.split("\\s+");
                if (parts.length > 1) {
                    try {
                        String lastPart = parts[parts.length - 1].replace(";", "");
                        repetitions = Integer.parseInt(lastPart);
                        commandOnly = clean.substring(0, clean.lastIndexOf(parts[parts.length - 1])).trim().replace(";", "");
                    } catch (NumberFormatException e) {
                        // Si no es número, mantener repetitions = 1
                    }
                }
                
                for (int i = 0; i < repetitions; i++) {
                    if (commandOnly.startsWith("avanzar")) {
                        commands.add("MOVE");
                    } else if (commandOnly.startsWith("girar-izquierda")) {
                        commands.add("TURNLEFT");
                    } else if (commandOnly.startsWith("dejar-zumbador")) {
                        commands.add("PUTBEEPER");
                    } else if (commandOnly.startsWith("coger-zumbador")) {
                        commands.add("PICKBEEPER");
                    }
                }
            }
            
            return commands;
        }
    }

    class StatusPanel extends JPanel {
        private JLabel statusLabel;
        
        public StatusPanel() {
            setLayout(new FlowLayout(FlowLayout.LEFT));
            statusLabel = new JLabel("Mundo 20x20 - Robot en (0,0) - Modo: Zumbadores (clic izquierdo: agregar, derecho: quitar)");
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            add(statusLabel);
        }
        
        public void setStatus(String message, boolean success) {
            statusLabel.setText(message);
            statusLabel.setForeground(success ? new Color(0, 100, 0) : Color.RED);
        }
        
        public void setLevelStatus(String levelName, int current, int total) {
            statusLabel.setText("Nivel: " + levelName + " (" + current + "/" + total + 
                ") - Llega al zumbador verde para completar");
            statusLabel.setForeground(new Color(0, 100, 0));
        }
    }

    static class GridPanel extends JPanel {
        private int cols, rows;
        private int cellSize = 35;
        private RobotState robot;
        private int[][] beepers;
        private boolean[][] walls;
        private boolean wallMode = false;
        private Image robotImage;
        private Point goalBeeper;

        public GridPanel(int cols, int rows) {
            this.cols = cols;
            this.rows = rows;
            setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));
            setBackground(new Color(245, 245, 245));
            setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));
            
            beepers = new int[rows][cols];
            walls = new boolean[rows][cols];
            robot = new RobotState(0, rows - 1, Direction.EAST);

            loadRobotImage();
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int c = e.getX() / cellSize;
                    int r = e.getY() / cellSize;
                    if (c < cols && r < rows) {
                        if (wallMode) {
                            walls[r][c] = !walls[r][c];
                        } else {
                            if (SwingUtilities.isLeftMouseButton(e)) {
                                beepers[r][c]++;
                            } else if (SwingUtilities.isRightMouseButton(e)) {
                                if (beepers[r][c] > 0) beepers[r][c]--;
                            }
                        }
                        repaint();
                    }
                }
            });
        }

        private void loadRobotImage() {
            try {
                URL url = getClass().getResource("robot-preview.png");
                if (url == null) {
                    System.err.println("No se encontró robot.png");
                    robotImage = null;
                    return;
                }
                robotImage = new ImageIcon(url).getImage();

                if (robotImage.getWidth(null) <= 0) {
                    System.err.println("Error al cargar la imagen robot.png");
                    robotImage = null;
                }
            } catch (Exception e) {
                System.err.println("Error inesperado cargando robot.png: " + e.getMessage());
                robotImage = null;
            }
        }

        public void reset(int cols, int rows) {
            KarelWorld world = (KarelWorld) SwingUtilities.getWindowAncestor(this);
            if (!world.levelMode) {
                this.cols = cols;
                this.rows = rows;
                beepers = new int[rows][cols];
                walls = new boolean[rows][cols];
                robot = new RobotState(0, rows - 1, Direction.EAST);
                goalBeeper = null;
            } else {
                // Si está en modo nivel, recargar el nivel actual
                world.loadCurrentLevel();
            }
            repaint();
        }

        public void clearAllWalls() {
            walls = new boolean[rows][cols];
            repaint();
        }
        
        public void clearAllBeepers() {
            beepers = new int[rows][cols];
            repaint();
        }

        public void setWallMode(boolean wallMode) {
            this.wallMode = wallMode;
        }
        
        public boolean isWallMode() {
            return wallMode;
        }
        
        public RobotState getRobot() {
            return robot;
        }
        
        public void loadLevel(LevelsManager.Level level) {
            this.cols = level.getCols();
            this.rows = level.getRows();
            beepers = new int[rows][cols];
            walls = new boolean[rows][cols];
            
            // Cargar barreras del nivel
            for (LevelsManager.Point wall : level.getWalls()) {
                if (wall.y < rows && wall.x < cols) {
                    walls[wall.y][wall.x] = true;
                }
            }
            
            // Posicionar robot
            LevelsManager.Point start = level.getRobotStart();
            robot = new RobotState(start.x, start.y, Direction.EAST);
            
            // Posicionar zumbador objetivo
            LevelsManager.Point goal = level.getBeeperGoal();
            goalBeeper = new Point(goal.x, goal.y);
            beepers[goal.y][goal.x] = level.getGoalBeeperCount();
            
            // Cargar zumbadores adicionales
            for (Map.Entry<LevelsManager.Point, Integer> entry : level.getAdditionalBeepers().entrySet()) {
                LevelsManager.Point beeperPoint = entry.getKey();
                if (beeperPoint.y < rows && beeperPoint.x < cols) {
                    beepers[beeperPoint.y][beeperPoint.x] = entry.getValue();
                }
            }
            
            setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Dibujar cuadrícula
            g2.setColor(new Color(220, 220, 220));
            for (int i = 0; i <= cols; i++) {
                g2.drawLine(i * cellSize, 0, i * cellSize, rows * cellSize);
            }
            for (int i = 0; i <= rows; i++) {
                g2.drawLine(0, i * cellSize, cols * cellSize, i * cellSize);
            }

            // Dibujar barreras
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (walls[r][c]) {
                        g2.setColor(new Color(100, 100, 100));
                        g2.fillRect(c * cellSize + 1, r * cellSize + 1, cellSize - 2, cellSize - 2);
                        
                        g2.setColor(new Color(70, 70, 70));
                        for (int i = 2; i < cellSize - 2; i += 6) {
                            g2.drawLine(c * cellSize + 2, r * cellSize + i, c * cellSize + cellSize - 2, r * cellSize + i);
                        }
                    }
                }
            }

            // Dibujar beepers
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (beepers[r][c] > 0) {
                        // Verificar si es el zumbador objetivo
                        boolean isGoal = (goalBeeper != null && c == goalBeeper.x && r == goalBeeper.y);
                        
                        GradientPaint beeperGradient;
                        if (isGoal) {
                            // Color especial para zumbador objetivo
                            beeperGradient = new GradientPaint(
                                c * cellSize + 20, r * cellSize + 8, new Color(0, 255, 0),
                                c * cellSize + 30, r * cellSize + 18, new Color(0, 180, 0)
                            );
                        } else {
                            beeperGradient = new GradientPaint(
                                c * cellSize + 20, r * cellSize + 8, new Color(255, 105, 180),
                                c * cellSize + 30, r * cellSize + 18, new Color(255, 20, 147)
                            );
                        }
                        
                        g2.setPaint(beeperGradient);
                        g2.fillOval(c * cellSize + 20, r * cellSize + 8, cellSize - 25, cellSize - 25);
                        
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("Arial", Font.BOLD, 9));
                        String count = String.valueOf(beepers[r][c]);
                        FontMetrics fm = g2.getFontMetrics();
                        int textWidth = fm.stringWidth(count);
                        int textHeight = fm.getHeight();
                        g2.drawString(count, c * cellSize + 20 + (cellSize - 25 - textWidth) / 2, 
                                     r * cellSize + 8 + (cellSize - 25 + textHeight) / 2 - 2);
                        
                        // Destacar zumbador objetivo con un borde
                        if (isGoal) {
                            g2.setColor(new Color(0, 100, 0));
                            g2.setStroke(new BasicStroke(2));
                            g2.drawOval(c * cellSize + 18, r * cellSize + 6, cellSize - 21, cellSize - 21);
                        }
                    }
                }
            }

            drawRobot(g2);
            
            if (cellSize > 30) {
                g2.setColor(new Color(180, 180, 255));
                g2.setFont(new Font("Arial", Font.PLAIN, 7));
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        int displayY = rows - 1 - r;
                        g2.drawString(c + "," + displayY, c * cellSize + 2, r * cellSize + 10);
                    }
                }
            }
        }

        private void drawRobot(Graphics2D g2) {
            int x = robot.col * cellSize;
            int y = robot.row * cellSize;
            
            if (robotImage != null) {
                int centerX = x + cellSize / 2;
                int centerY = y + cellSize / 2;
                
                AffineTransform oldTransform = g2.getTransform();
                
                double angle = 0;
                switch (robot.dir) {
                    case NORTH: angle = Math.toRadians(0); break;
                    case EAST: angle = Math.toRadians(90); break;
                    case SOUTH: angle = Math.toRadians(180); break;
                    case WEST: angle = Math.toRadians(270); break;
                }
                
                g2.rotate(angle, centerX, centerY);
                
                int imgSize = cellSize - 10;
                int imgX = centerX - imgSize / 2;
                int imgY = centerY - imgSize / 2;
                g2.drawImage(robotImage, imgX, imgY, imgSize, imgSize, this);
                
                g2.setTransform(oldTransform);
            } else {
                GradientPaint robotGradient = new GradientPaint(
                    x + 5, y + 5, new Color(30, 144, 255),
                    x + cellSize - 5, y + cellSize - 5, new Color(0, 0, 139)
                );
                g2.setPaint(robotGradient);
                g2.fillRoundRect(x + 4, y + 4, cellSize - 8, cellSize - 8, 10, 10);
                
                g2.setColor(new Color(25, 25, 112));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(x + 4, y + 4, cellSize - 8, cellSize - 8, 10, 10);

                g2.setColor(Color.YELLOW);
                int centerX = x + cellSize / 2;
                int centerY = y + cellSize / 2;
                int[] xs, ys;
                
                switch (robot.dir) {
                    case NORTH:
                        xs = new int[]{centerX, centerX - 6, centerX + 6};
                        ys = new int[]{y + 8, y + 20, y + 20};
                        break;
                    case EAST:
                        xs = new int[]{x + cellSize - 8, x + 18, x + 18};
                        ys = new int[]{centerY, centerY - 6, centerY + 6};
                        break;
                    case SOUTH:
                        xs = new int[]{centerX, centerX - 6, centerX + 6};
                        ys = new int[]{y + cellSize - 8, y + cellSize - 20, y + cellSize - 20};
                        break;
                    default: // WEST
                        xs = new int[]{x + 8, x + cellSize - 18, x + cellSize - 18};
                        ys = new int[]{centerY, centerY - 6, centerY + 6};
                }
                g2.fillPolygon(xs, ys, 3);
            }
        }

        public boolean move() {
            int newRow = robot.row;
            int newCol = robot.col;
            
            switch (robot.dir) {
                case NORTH: newRow--; break;
                case EAST: newCol++; break;
                case SOUTH: newRow++; break;
                case WEST: newCol--; break;
            }
            
            if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols) {
                if (!walls[newRow][newCol]) {
                    robot.row = newRow;
                    robot.col = newCol;
                    repaint();
                    return true;
                }
            }
            return false;
        }

        public void turnLeft() {
            robot.dir = robot.dir.left();
            repaint();
        }

        public void turnRight() {
            robot.dir = robot.dir.right();
            repaint();
        }

        public void putBeeper() {
            beepers[robot.row][robot.col]++;
            repaint();
        }

        public boolean pickBeeper() {
            if (beepers[robot.row][robot.col] > 0) {
                beepers[robot.row][robot.col]--;
                repaint();
                return true;
            }
            return false;
        }

        public boolean frontIsClear() {
            int newRow = robot.row;
            int newCol = robot.col;
            
            switch (robot.dir) {
                case NORTH: newRow--; break;
                case EAST: newCol++; break;
                case SOUTH: newRow++; break;
                case WEST: newCol--; break;
            }
            
            return newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols && !walls[newRow][newCol];
        }

        public boolean nextToBeeper() {
            return beepers[robot.row][robot.col] > 0;
        }
    }

    static class RobotState {
        int col, row;
        Direction dir;
        
        public RobotState(int col, int row, Direction dir) {
            this.col = col;
            this.row = row;
            this.dir = dir;
        }
    }

    enum Direction {
        NORTH, EAST, SOUTH, WEST;
        
        public Direction left() {
            return values()[(ordinal() + 3) % 4];
        }
        
        public Direction right() {
            return values()[(ordinal() + 1) % 4];
        }
    }

    static class CommandExecutor {
        private final GridPanel grid;
        private final StatusPanel statusPanel;
        private final int delay = 400;
        
        public CommandExecutor(GridPanel grid, StatusPanel statusPanel) {
            this.grid = grid;
            this.statusPanel = statusPanel;
        }
        
        public void executeCommands(java.util.List<String> commands) {
            new Thread(() -> {
                for (String cmd : commands) {
                    try {
                        Thread.sleep(delay);
                        boolean success = executeCommand(cmd);
                        
                        SwingUtilities.invokeLater(() -> {
                            if (success) {
                                statusPanel.setStatus("Ejecutado: " + cmd, true);
                            } else {
                                statusPanel.setStatus("Error: " + cmd + " (barrera o límite)", false);
                            }
                        });
                    } catch (InterruptedException e) {
                        break;
                    }
                }
                
                SwingUtilities.invokeLater(() -> {
                    statusPanel.setStatus("Ejecución completada", true);
                });
            }).start();
        }
        
        private boolean executeCommand(String cmd) {
            switch (cmd.toUpperCase()) {
                case "MOVE":
                    return grid.move();
                case "TURNLEFT":
                    grid.turnLeft();
                    return true;
                case "TURNRIGHT":
                    grid.turnRight();
                    return true;
                case "PUTBEEPER":
                    grid.putBeeper();
                    return true;
                case "PICKBEEPER":
                    return grid.pickBeeper();
                default:
                    return false;
            }
        }
    }

    // Clase LevelsManager 
    static class LevelsManager {
        private java.util.List<Level> levels;
        private int currentLevel;
        
        public LevelsManager() {
            levels = new ArrayList<>();
            initializeLevels();
            currentLevel = 0;
        }
        
        private void initializeLevels() {
            // Nivel 1 - Laberinto introductorio (más desafiante)
            Level level1 = new Level(12, 12, "Nivel 1 - El Inicio");
            createLevel1(level1);
            
            // Nivel 2 - Laberinto con caminos alternativos
            Level level2 = new Level(15, 15, "Nivel 2 - Camino Dividido");
            createLevel2(level2);
            
            // Nivel 3 - Laberinto complejo con trampas
            Level level3 = new Level(18, 18, "Nivel 3 - El Desafío Final");
            createLevel3(level3);
            
            levels.add(level1);
            levels.add(level2);
            levels.add(level3);
        }
        
        private void createLevel1(Level level) {
            // Barrera superior
            for (int i = 2; i < 10; i++) {
                level.addWall(i, 2);
            }
            
            // Barreras verticales
            for (int i = 3; i < 9; i++) {
                level.addWall(4, i);
                level.addWall(8, i);
            }
            
            // Túneles y pasillos
            for (int i = 5; i < 8; i++) {
                level.addWall(i, 5);
            }
            
            // Esquina con obstáculos
            level.addWall(1, 8);
            level.addWall(2, 8);
            level.addWall(3, 8);
            level.addWall(3, 7);
            
            // Pasillo con giro obligado
            for (int i = 6; i < 11; i++) {
                level.addWall(i, 9);
            }
            for (int i = 7; i < 10; i++) {
                level.addWall(10, i);
            }
            
            // Zumbador en posición estratégica
            level.setBeeper(10, 1, 1);
            level.setRobotStart(1, 10);
        }
        
        private void createLevel2(Level level) {

            // Barreras exteriores con aberturas
            for (int i = 1; i < 14; i++) {
                if (i != 5 && i != 6) level.addWall(i, 1);
                if (i != 8 && i != 9) level.addWall(i, 13);
            }
            for (int i = 1; i < 14; i++) {
                if (i != 3 && i != 4) level.addWall(1, i);
                if (i != 10 && i != 11) level.addWall(13, i);
            }
            
            // Estructura central en espiral
            for (int i = 3; i < 12; i++) {
                level.addWall(i, 3);
            }
            for (int i = 3; i < 12; i++) {
                level.addWall(i, 11);
            }
            for (int i = 4; i < 11; i++) {
                level.addWall(3, i);
                level.addWall(11, i);
            }
            
            // Barreras internas que crean caminos alternativos
            for (int i = 5; i < 10; i++) {
                if (i != 7) level.addWall(i, 5);
            }
            for (int i = 5; i < 10; i++) {
                if (i != 7) level.addWall(i, 9);
            }
            
            // Columnas internas
            level.addWall(6, 7);
            level.addWall(8, 7);
            level.addWall(7, 6);
            level.addWall(7, 8);
            
            // Túneles y pasadizos secretos
            for (int i = 4; i < 7; i++) {
                level.addWall(5, i);
            }
            for (int i = 8; i < 11; i++) {
                level.addWall(9, i);
            }
            
            level.setBeeper(12, 2, 1);
            level.setRobotStart(2, 12);
        }
        
        private void createLevel3(Level level) {
            // Tangamandapio
            // Patrón de entrada laberíntica
            for (int i = 1; i < 17; i++) {
                if (i < 6 || i > 10) level.addWall(i, 1);
            }
            
            // Estructura principal en forma de laberinto
            int[][] mazePattern = {
                {3,3}, {3,4}, {3,5}, {3,6}, {3,7}, {3,8}, {3,9}, {3,10}, {3,11}, {3,12}, {3,13}, {3,14},
                {4,3}, {5,3}, {6,3}, {7,3}, {8,3}, {9,3}, {10,3}, {11,3}, {12,3}, {13,3}, {14,3},
                {14,4}, {14,5}, {14,6}, {14,7}, {14,8}, {14,9}, {14,10}, {14,11}, {14,12}, {14,13}, {14,14},
                {4,14}, {5,14}, {6,14}, {7,14}, {8,14}, {9,14}, {10,14}, {11,14}, {12,14}, {13,14},
                {5,5}, {5,6}, {5,7}, {5,8}, {5,9}, {5,10}, {5,11}, {5,12},
                {6,5}, {7,5}, {8,5}, {9,5}, {10,5}, {11,5}, {12,5},
                {12,6}, {12,7}, {12,8}, {12,9}, {12,10}, {12,11}, {12,12},
                {6,12}, {7,12}, {8,12}, {9,12}, {10,12}, {11,12},
                {7,7}, {7,8}, {7,9}, {7,10},
                {8,7}, {9,7}, {10,7},
                {10,8}, {10,9}, {10,10},
                {8,10}, {9,10},
                {9,8}, {9,9}
            };
            
            for (int[] coord : mazePattern) {
                level.addWall(coord[0], coord[1]);
            }
            
            // Barreras adicionales para crear rutas más complejas
            int[][] additionalWalls = {
                {4,6}, {4,10}, {6,8}, {6,10}, {8,8}, {10,12}, {12,4}, {13,6}, {13,10}
            };
            
            for (int[] coord : additionalWalls) {
                level.addWall(coord[0], coord[1]);
            }
            
            // Algunos zumbadores de distracción (pero solo uno es el objetivo)
            level.addBeeper(8, 9, 1);  // Zumbador falso
            level.addBeeper(12, 7, 1); // Zumbador falso
            
            level.setBeeper(15, 2, 1); // Zumbador objetivo real
            level.setRobotStart(1, 15);
        }
        
        public Level getCurrentLevel() {
            if (currentLevel < levels.size()) {
                return levels.get(currentLevel);
            }
            return null;
        }
        
        public boolean hasNextLevel() {
            return currentLevel < levels.size() - 1;
        }
        
        public void nextLevel() {
            if (hasNextLevel()) {
                currentLevel++;
            }
        }
        
        public void reset() {
            currentLevel = 0;
        }
        
        public int getCurrentLevelNumber() {
            return currentLevel + 1;
        }
        
        public int getTotalLevels() {
            return levels.size();
        }
        
        static class Level {
            private int cols, rows;
            private String name;
            private java.util.Set<Point> walls;
            private Point robotStart;
            private Point beeperGoal;
            private int goalBeeperCount;
            private java.util.Map<Point, Integer> additionalBeepers;
            
            public Level(int cols, int rows, String name) {
                this.cols = cols;
                this.rows = rows;
                this.name = name;
                this.walls = new java.util.HashSet<>();
                this.robotStart = new Point(0, rows - 1);
                this.beeperGoal = new Point(cols - 1, 0);
                this.goalBeeperCount = 1;
                this.additionalBeepers = new java.util.HashMap<>();
            }
            
            public void addWall(int col, int row) {
                walls.add(new Point(col, row));
            }
            
            public void setRobotStart(int col, int row) {
                robotStart = new Point(col, row);
            }
            
            public void setBeeper(int col, int row, int count) {
                beeperGoal = new Point(col, row);
                goalBeeperCount = count;
            }
            
            public void addBeeper(int col, int row, int count) {
                additionalBeepers.put(new Point(col, row), count);
            }
            
            // Getters
            public int getCols() { return cols; }
            public int getRows() { return rows; }
            public String getName() { return name; }
            public java.util.Set<Point> getWalls() { return walls; }
            public Point getRobotStart() { return robotStart; }
            public Point getBeeperGoal() { return beeperGoal; }
            public int getGoalBeeperCount() { return goalBeeperCount; }
            public java.util.Map<Point, Integer> getAdditionalBeepers() { return additionalBeepers; }
        }
        
        static class Point {
            int x, y;
            public Point(int x, int y) {
                this.x = x;
                this.y = y;
            }
            
            @Override
            public boolean equals(Object obj) {
                if (this == obj) return true;
                if (obj == null || getClass() != obj.getClass()) return false;
                Point point = (Point) obj;
                return x == point.x && y == point.y;
            }
            
            @Override
            public int hashCode() {
                return java.util.Objects.hash(x, y);
            }
        }
    }
}