import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class BoggleGame implements BoggleGameInterface{

    @Override
    public char[][] generateBoggleBoard(int size) {
        if(size <= 0){
            return null;
        }
        int stringLength = size*size;
        if(stringLength <= 0){
            return null;
        }
        String s = generateRandomString(stringLength);
        char[][] board = new char[size][size];
        for(int i=0; i<size; i++){
            for(int j=0; j<size; j++){
                board[i][j] = s.charAt(i*size+j);
            }
        }
        return board;
    }

    @Override
    public int countWords(char[][] boggleBoard, DictInterface dictionary) {
        Set<String> foundWords = new HashSet<>();
        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                findWordsDFS(boggleBoard, dictionary, i, j, visited, new StringBuilder(), foundWords, -1);
            }
        }
        return foundWords.size();
    }

    @Override
    public int countWordsOfCertainLength(char[][] boggleBoard, DictInterface dictionary, int wordLength) {
        Set<String> foundWords = new HashSet<>();
        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                findWordsDFS(boggleBoard, dictionary, i, j, visited, new StringBuilder(), foundWords, wordLength);
            }
        }
        return foundWords.size();
    }

    @Override
    public boolean isWordInDictionary(DictInterface dictionary, String word) {
        if (word == null) return false;
        int result = dictionary.searchPrefix(new StringBuilder(word.toLowerCase()));
        return result == 2 || result == 3;
    }

    @Override
    public boolean isWordInBoard(char[][] boggleBoard, String word) {
        if (word == null || word.length() == 0) return false;
        
        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (Character.toLowerCase(boggleBoard[i][j]) == Character.toLowerCase(word.charAt(0))) {
                    if (searchForWordDFS(boggleBoard, word, 1, i, j, visited)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public String anyWord(char[][] boggleBoard, DictInterface dictionary) {
        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                String result = findAnyWordDFS(boggleBoard, dictionary, i, j, visited, new StringBuilder(), -1);
                if (result != null) return result;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Tile> markWordInBoard(char[][] boggleBoard, String word) {
        if (word == null || word.length() == 0) return null;

        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (Character.toLowerCase(boggleBoard[i][j]) == Character.toLowerCase(word.charAt(0))) {
                    ArrayList<Tile> path = new ArrayList<>();
                    path.add(new Tile(i, j));
                    visited[i][j] = true;
                    
                    if (markWordDFS(boggleBoard, word, 1, i, j, visited, path)) {
                        return path;
                    }
                    
                    visited[i][j] = false;
                }
            }
        }
        return null;
    }

    @Override
    public boolean checkTiles(char[][] boggleBoard, ArrayList<Tile> tiles, String word) {
        if (tiles == null || word == null || tiles.size() != word.length()) {
            return false;
        }

        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        HashSet<String> seenTiles = new HashSet<>();

        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            
            // check bounds
            if (t.row < 0 || t.row >= rows || t.col < 0 || t.col >= cols) {
                return false;
            }

            // check duplicates
            String key = t.row + "," + t.col;
            if (seenTiles.contains(key)) {
                return false;
            }
            seenTiles.add(key);

            // check character match
            if (Character.toLowerCase(boggleBoard[t.row][t.col]) != Character.toLowerCase(word.charAt(i))) {
                return false;
            }

            // check adjacency
            if (i > 0) {
                Tile prev = tiles.get(i - 1);
                if (Math.abs(t.row - prev.row) > 1 || Math.abs(t.col - prev.col) > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public String anyWord(char[][] boggleBoard, DictInterface dictionary, int length) {
        int rows = boggleBoard.length;
        int cols = boggleBoard[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                String result = findAnyWordDFS(boggleBoard, dictionary, i, j, visited, new StringBuilder(), length);
                if (result != null) return result;
            }
        }
        return null;
    }

    /*----------------------------------------
     *       helper methods
     *----------------------------------------*/

    private void findWordsDFS(char[][] board, DictInterface dict, int r, int c, boolean[][] visited, StringBuilder currentStr, Set<String> foundWords, int targetLength) {
        
        visited[r][c] = true;
        currentStr.append(Character.toLowerCase(board[r][c]));

        int status = dict.searchPrefix(currentStr);

        if (status != 0) {
            if (targetLength == -1) {
                if (currentStr.length() >= 3 && (status == 2 || status == 3)) {
                    foundWords.add(currentStr.toString());
                }
            } else {
                if (currentStr.length() == targetLength && (status == 2 || status == 3)) {
                    foundWords.add(currentStr.toString());
                }
            }

            if ((status == 1 || status == 3)) {
                if (targetLength == -1 || currentStr.length() < targetLength) {
                    traverseNeighbors(board, dict, r, c, visited, currentStr, foundWords, targetLength);
                }
            }
        }

        currentStr.deleteCharAt(currentStr.length() - 1);
        visited[r][c] = false;
    }

    private void traverseNeighbors(char[][] board, DictInterface dict, int r, int c, boolean[][] visited, StringBuilder currentStr, Set<String> foundWords, int targetLength) {
        int rows = board.length;
        int cols = board[0].length;

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int nr = r + i;
                int nc = c + j;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !visited[nr][nc]) {
                    findWordsDFS(board, dict, nr, nc, visited, currentStr, foundWords, targetLength);
                }
            }
        }
    }

    private String findAnyWordDFS(char[][] board, DictInterface dict, int r, int c, boolean[][] visited, StringBuilder currentStr, int targetLength) {
        visited[r][c] = true;
        currentStr.append(Character.toLowerCase(board[r][c]));

        int status = dict.searchPrefix(currentStr);
        String found = null;

        if (status != 0) {
            if (targetLength == -1) {
                if (currentStr.length() >= 3 && (status == 2 || status == 3)) {
                    found = currentStr.toString();
                }
            } else {
                if (currentStr.length() == targetLength && (status == 2 || status == 3)) {
                    found = currentStr.toString();
                }
            }

            if (found != null) {
                visited[r][c] = false; 
                return found; 
            }

            if ((status == 1 || status == 3)) {
                 if (targetLength == -1 || currentStr.length() < targetLength) {
                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            if (i == 0 && j == 0) continue;
                            int nr = r + i;
                            int nc = c + j;
                            if (nr >= 0 && nr < board.length && nc >= 0 && nc < board[0].length && !visited[nr][nc]) {
                                String res = findAnyWordDFS(board, dict, nr, nc, visited, currentStr, targetLength);
                                if (res != null) return res;
                            }
                        }
                    }
                 }
            }
        }

        currentStr.deleteCharAt(currentStr.length() - 1);
        visited[r][c] = false;
        return null;
    }

    private boolean searchForWordDFS(char[][] board, String word, int index, int r, int c, boolean[][] visited) {
        if (index == word.length()) {
            return true;
        }

        visited[r][c] = true;
        
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                
                int nr = r + i;
                int nc = c + j;
                
                if (nr >= 0 && nr < board.length && nc >= 0 && nc < board[0].length && !visited[nr][nc] && Character.toLowerCase(board[nr][nc]) == Character.toLowerCase(word.charAt(index))) {
                    
                    if (searchForWordDFS(board, word, index + 1, nr, nc, visited)) {
                        return true;
                    }
                }
            }
        }

        visited[r][c] = false;
        return false;
    }

    private boolean markWordDFS(char[][] board, String word, int index, int r, int c, boolean[][] visited, ArrayList<Tile> path) {
        if (index == word.length()) {
            return true;
        }

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                
                int nr = r + i;
                int nc = c + j;
                
                if (nr >= 0 && nr < board.length && nc >= 0 && nc < board[0].length && !visited[nr][nc] && Character.toLowerCase(board[nr][nc]) == Character.toLowerCase(word.charAt(index))) {
                    
                    visited[nr][nc] = true;
                    path.add(new Tile(nr, nc));
                    
                    if (markWordDFS(board, word, index + 1, nr, nc, visited, path)) {
                        return true;
                    }
                    
                    path.remove(path.size() - 1);
                    visited[nr][nc] = false;
                }
            }
        }
        return false;
    }

    private String generateRandomString(int length) {
        int leftLimit = 97; // letter 'a'
        int rightLimit = 122; // letter 'z'
        int targetStringLength = length;
        Random random = new Random();

        String generatedString = random.ints(leftLimit, rightLimit + 1)
                .limit(targetStringLength)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString().toUpperCase();

        // System.out.println(generatedString);
        return generatedString;
    }
    
}
