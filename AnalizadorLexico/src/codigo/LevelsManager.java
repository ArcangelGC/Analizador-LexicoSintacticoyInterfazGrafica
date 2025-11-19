package codigo;

import java.util.*;

public class LevelsManager {
    private List<Level> levels;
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
        // Patrón de barreras más interesante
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
        // Laberinto con múltiples caminos y decisiones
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
        // Laberinto complejo tipo maze con múltiples rutas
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
    
    public static class Level {
        private int cols, rows;
        private String name;
        private Set<Point> walls;
        private Point robotStart;
        private Point beeperGoal;
        private int goalBeeperCount;
        private Map<Point, Integer> additionalBeepers;
        
        public Level(int cols, int rows, String name) {
            this.cols = cols;
            this.rows = rows;
            this.name = name;
            this.walls = new HashSet<>();
            this.robotStart = new Point(0, rows - 1);
            this.beeperGoal = new Point(cols - 1, 0);
            this.goalBeeperCount = 1;
            this.additionalBeepers = new HashMap<>();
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
        public Set<Point> getWalls() { return walls; }
        public Point getRobotStart() { return robotStart; }
        public Point getBeeperGoal() { return beeperGoal; }
        public int getGoalBeeperCount() { return goalBeeperCount; }
        public Map<Point, Integer> getAdditionalBeepers() { return additionalBeepers; }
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
            return Objects.hash(x, y);
        }
    }
}