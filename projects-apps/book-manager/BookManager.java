import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

// ==================== CUSTOM ROUNDED BUTTON CLASS ====================
class RoundedButton extends JButton {
    private Color baseColor;
    private Color hoverColor;

    public RoundedButton(String text, Color baseColor, Color hoverColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 12));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
                repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(baseColor);
                repaint();
            }
        });
        setBackground(baseColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - 2;
        g2.drawString(getText(), x, y);
        
        g2.dispose();
    }
}

// ==================== MODEL ====================
class Book {
    private String isbn, title, author, category, subcategory, series;
    private boolean available;

    public Book(String isbn, String title, String author,
                String category, String subcategory, String series, boolean available) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.subcategory = subcategory;
        this.series = (series == null) ? "" : series;
        this.available = available;
    }

    public String getIsbn()        { return isbn; }
    public String getTitle()       { return title; }
    public String getAuthor()      { return author; }
    public String getCategory()    { return category; }
    public String getSubcategory() { return subcategory; }
    public String getSeries()      { return series; }
    public boolean isAvailable()   { return available; }

    public void setTitle(String title)            { this.title = title; }
    public void setAuthor(String author)          { this.author = author; }
    public void setCategory(String category)      { this.category = category; }
    public void setSubcategory(String subcategory){ this.subcategory = subcategory; }
    public void setSeries(String series)          { this.series = (series == null) ? "" : series; }
    public void setAvailable(boolean available)   { this.available = available; }

    @Override
    public String toString() {
        return title + " by " + author + " (" + isbn + ")";
    }
}

// ==================== TREE NODE ====================
class TreeNode {
    private String name, type, isbn;
    private List<TreeNode> children;

    public TreeNode(String name, String type, String isbn) {
        this.name = name;
        this.type = type;
        this.isbn = isbn;
        this.children = new ArrayList<>();
    }

    public void addChild(TreeNode child)    { children.add(child); }
    public void removeChild(TreeNode child) { children.remove(child); }

    public String getName()             { return name; }
    public String getType()             { return type; }
    public String getIsbn()             { return isbn; }
    public List<TreeNode> getChildren() { return children; }
    public void setName(String name)    { this.name = name; }
}

// ==================== BOOK TREE ====================
class BookTree {
    private TreeNode root;

    public BookTree() {
        root = new TreeNode("Library", "Root", null);
    }

    public TreeNode getRoot() { return root; }

    private TreeNode findChild(TreeNode parent, String name) {
        for (TreeNode c : parent.getChildren())
            if (c.getName().equalsIgnoreCase(name)) return c;
        return null;
    }

    public void addBook(Book b) {
        TreeNode cat = findChild(root, b.getCategory());
        if (cat == null) {
            cat = new TreeNode(b.getCategory(), "Category", null);
            root.addChild(cat);
        }
        TreeNode sub = findChild(cat, b.getSubcategory());
        if (sub == null) {
            sub = new TreeNode(b.getSubcategory(), "Subcategory", null);
            cat.addChild(sub);
        }

        TreeNode parent;
        if (b.getSeries() != null && !b.getSeries().isEmpty()) {
            parent = findChild(sub, b.getSeries());
            if (parent == null) {
                parent = new TreeNode(b.getSeries(), "Series", null);
                sub.addChild(parent);
            }
        } else {
            parent = sub;
        }

        if (findChild(parent, b.getTitle()) == null) {
            parent.addChild(new TreeNode(b.getTitle(), "Book", b.getIsbn()));
        }
    }

    public TreeNode searchByTitle(String title) {
        return searchByTitleHelper(root, title);
    }

    public TreeNode searchByIsbn(String isbn) {
        return searchByIsbnHelper(root, isbn);
    }

    private TreeNode searchByTitleHelper(TreeNode node, String title) {
        if (node.getType().equals("Book") && node.getName().equalsIgnoreCase(title))
            return node;
        for (TreeNode c : node.getChildren()) {
            TreeNode f = searchByTitleHelper(c, title);
            if (f != null) return f;
        }
        return null;
    }

    private TreeNode searchByIsbnHelper(TreeNode node, String isbn) {
        if (isbn.equals(node.getIsbn())) return node;
        for (TreeNode c : node.getChildren()) {
            TreeNode f = searchByIsbnHelper(c, isbn);
            if (f != null) return f;
        }
        return null;
    }

    public String getPath(TreeNode target) {
        List<String> path = new ArrayList<>();
        findPath(root, target, path);
        return String.join(" → ", path);
    }

    private boolean findPath(TreeNode node, TreeNode target, List<String> path) {
        path.add(node.getName());
        if (node == target) return true;
        for (TreeNode c : node.getChildren())
            if (findPath(c, target, path)) return true;
        path.remove(path.size() - 1);
        return false;
    }

    public void preorder(TreeNode node, StringBuilder sb, int depth) {
        sb.append("  ".repeat(depth)).append(node.getName());
        if (node.getIsbn() != null) sb.append(" [").append(node.getIsbn()).append("]");
        else if (node.getType().equals("Series")) sb.append(" (series)");
        sb.append("\n");
        for (TreeNode c : node.getChildren()) preorder(c, sb, depth + 1);
    }

    public void levelOrder(StringBuilder sb) {
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            sb.append(n.getName());
            if (n.getIsbn() != null) sb.append(" [").append(n.getIsbn()).append("]");
            else if (n.getType().equals("Series")) sb.append(" (series)");
            sb.append("\n");
            q.addAll(n.getChildren());
        }
    }

    public void removeBook(String isbn) {
        removeHelper(root, isbn);
        cleanupEmptySeries(root);
    }

    private boolean removeHelper(TreeNode node, String isbn) {
        for (int i = 0; i < node.getChildren().size(); i++) {
            TreeNode c = node.getChildren().get(i);
            if (isbn.equals(c.getIsbn())) {
                node.removeChild(c);
                return true;
            }
            if (removeHelper(c, isbn)) return true;
        }
        return false;
    }

    private void cleanupEmptySeries(TreeNode node) {
        for (int i = node.getChildren().size() - 1; i >= 0; i--) {
            TreeNode c = node.getChildren().get(i);
            cleanupEmptySeries(c);
            if (c.getType().equals("Series") && c.getChildren().isEmpty()) {
                node.removeChild(c);
            }
        }
    }
}

// ==================== HASH TABLE ====================
class HashTable {
    public static final int SIZE = 31;
    private LinkedList<Book>[] buckets;

    @SuppressWarnings("unchecked")
    public HashTable() {
        buckets = new LinkedList[SIZE];
        for (int i = 0; i < SIZE; i++) buckets[i] = new LinkedList<>();
    }

    public int hash(String key) {
        int sum = 0;
        for (int i = 0; i < key.length(); i++)
            sum = (sum * 31 + key.charAt(i)) % SIZE;
        return Math.abs(sum);
    }

    public void insert(Book b) { buckets[hash(b.getIsbn())].add(b); }

    public Book search(String isbn) {
        for (Book b : buckets[hash(isbn)])
            if (b.getIsbn().equals(isbn)) return b;
        return null;
    }

    public void delete(String isbn) {
        buckets[hash(isbn)].removeIf(b -> b.getIsbn().equals(isbn));
    }

    public int total() {
        int count = 0;
        for (LinkedList<Book> b : buckets) count += b.size();
        return count;
    }

    public String dump() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            if (buckets[i].isEmpty()) continue;
            sb.append("Bucket ").append(i).append(": ");
            for (int j = 0; j < buckets[i].size(); j++) {
                if (j > 0) sb.append(" -> ");
                sb.append(buckets[i].get(j).getIsbn());
            }
            sb.append("\n");
        }
        return sb.length() == 0 ? "(empty)\n" : sb.toString();
    }
}

// ==================== GRAPH ====================
class Graph {

    public static class Edge {
        private String to;
        private double weight;
        private String type;

        public Edge(String to, double weight, String type) {
            this.to = to;
            this.weight = weight;
            this.type = type;
        }
        public String getTo()     { return to; }
        public double getWeight() { return weight; }
        public String getType()   { return type; }
    }

    private Map<String, List<Edge>> adjacency;

    public Graph() {
        adjacency = new LinkedHashMap<>();
    }

    public void addVertex(String id) { adjacency.putIfAbsent(id, new ArrayList<>()); }

    public void addEdge(String a, String b, double weight, String type) {
        addVertex(a); addVertex(b);
        for (Edge e : adjacency.get(a)) if (e.getTo().equals(b)) return;
        adjacency.get(a).add(new Edge(b, weight, type));
        adjacency.get(b).add(new Edge(a, weight, type));
    }

    public List<String> bfs(String start) {
        List<String> order = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> q = new LinkedList<>();
        q.add(start); visited.add(start);
        while (!q.isEmpty()) {
            String u = q.poll(); order.add(u);
            for (Edge e : adjacency.get(u))
                if (visited.add(e.getTo())) q.add(e.getTo());
        }
        return order;
    }

    public List<String> dfs(String start) {
        List<String> order = new ArrayList<>();
        dfsHelper(start, new HashSet<>(), order);
        return order;
    }

    private void dfsHelper(String u, Set<String> visited, List<String> order) {
        visited.add(u); order.add(u);
        for (Edge e : adjacency.get(u))
            if (!visited.contains(e.getTo())) dfsHelper(e.getTo(), visited, order);
    }

    public List<String> neighbors(String id) {
        List<String> list = new ArrayList<>();
        if (!adjacency.containsKey(id)) return list;
        for (Edge e : adjacency.get(id)) list.add(e.getTo());
        return list;
    }

    public String edgeType(String from, String to) {
        if (!adjacency.containsKey(from)) return "";
        for (Edge e : adjacency.get(from))
            if (e.getTo().equals(to)) return e.getType();
        return "";
    }

    public List<String> shortestPath(String src, String dst) {
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        for (String v : adjacency.keySet()) dist.put(v, Double.MAX_VALUE);
        dist.put(src, 0.0);

        PriorityQueue<String> pq = new PriorityQueue<>(
                Comparator.comparingDouble(v -> dist.getOrDefault(v, Double.MAX_VALUE)));
        pq.add(src);

        while (!pq.isEmpty()) {
            String u = pq.poll();
            if (u.equals(dst)) break;
            for (Edge e : adjacency.get(u)) {
                double nd = dist.get(u) + e.getWeight();
                if (nd < dist.get(e.getTo())) {
                    dist.put(e.getTo(), nd);
                    prev.put(e.getTo(), u);
                    pq.add(e.getTo());
                }
            }
        }

        if (dist.getOrDefault(dst, Double.MAX_VALUE) == Double.MAX_VALUE)
            return Collections.emptyList();

        LinkedList<String> path = new LinkedList<>();
        for (String at = dst; at != null; at = prev.get(at)) path.addFirst(at);
        return path;
    }

    public void removeVertex(String id) {
        adjacency.remove(id);
        for (List<Edge> list : adjacency.values())
            list.removeIf(e -> e.getTo().equals(id));
    }

    public int edgeCount() {
        int count = 0;
        for (List<Edge> l : adjacency.values()) count += l.size();
        return count / 2;
    }

    public Set<String> getVertices() { return adjacency.keySet(); }
    public Map<String, List<Edge>> getAdjacency() { return adjacency; }
}

// ==================== MAIN APPLICATION ====================
public class BookManager extends JFrame {

    // ===== COLORS =====
    static final Color BROWN_DARK   = new Color(74, 45, 32);
    static final Color BROWN_MID    = new Color(139, 94, 60);
    static final Color BROWN_LIGHT  = new Color(181, 131, 90);
    static final Color BLUE_DARK    = new Color(30, 58, 95);
    static final Color BLUE_MID     = new Color(62, 108, 168);
    static final Color BEIGE_LIGHT  = new Color(245, 235, 220);
    static final Color BEIGE_MID    = new Color(230, 210, 185);
    static final Color TEXT_DARK    = new Color(50, 40, 30);
    static final Color GOLD         = new Color(200, 140, 0);

    // ===== OBJECTS =====
    private BookTree tree;
    private HashTable table;
    private Graph graph;
    private Map<String, Book> books;

    // ===== UI =====
    private JPanel cards;
    private DefaultTreeModel treeModel;
    private DefaultMutableTreeNode treeRoot;
    private JTextArea traversalArea, hashArea, graphResultArea, resultsArea;
    private JTextArea dataLog;
    private GraphPanel graphPanel;
    private JTextField quickSearch, hashSearch, treeSearchField;
    private JComboBox<String> startCombo, endCombo;
    private JLabel booksLabel, categoriesLabel, edgesLabel;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField isbnF, titleF, authorF, subF, seriesF;
    private JComboBox<String> catF;

    // ===== MAIN =====
    public static void main(String[] args) {
        BookTree tree = new BookTree();
        HashTable table = new HashTable();
        Graph graph = new Graph();
        Map<String, Book> books = new LinkedHashMap<>();

        BookManager manager = new BookManager(tree, table, graph, books);
        manager.loadData("library_data.txt");
        if (books.isEmpty()) manager.seedFallback();

        SwingUtilities.invokeLater(() -> {
            manager.setVisible(true);
            manager.refreshAll();
        });
    }

    // ===== CONSTRUCTOR =====
    public BookManager(BookTree tree, HashTable table, Graph graph, Map<String, Book> books) {
        super("Book Manager — Library Book Management and Recommendation System");
        this.tree = tree;
        this.table = table;
        this.graph = graph;
        this.books = books;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250, 780);
        setLocationRelativeTo(null);

        cards = new JPanel(new CardLayout());
        cards.add(buildDashboard(), "Dashboard");
        cards.add(buildTreePanel(), "Tree");
        cards.add(buildHashPanel(), "Hash");
        cards.add(buildGraphPanel(), "Graph");
        cards.add(buildDataPanel(), "Data");

        add(buildSidebar(), BorderLayout.WEST);
        add(cards, BorderLayout.CENTER);
        updateStats();
    }

    // ===== DATA LOADING =====
    private void loadData(String path) {
        Path p = Paths.get(path);
        if (!Files.exists(p)) return;
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] t = line.split("\\|");
                if (t[0].equals("BOOK")) {
                    String series = (t.length > 6) ? t[6] : "";
                    Book b = new Book(t[1], t[2], t[3], t[4], t[5], series, true);
                    books.put(b.getIsbn(), b);
                    tree.addBook(b);
                    table.insert(b);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading: " + ex.getMessage());
        }
        buildGraphEdges();
    }

    private void buildGraphEdges() {
        List<Book> all = new ArrayList<>(books.values());
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                Book a = all.get(i);
                Book b = all.get(j);

                if (!a.getSeries().isEmpty()
                        && a.getSeries().equalsIgnoreCase(b.getSeries())) {
                    graph.addEdge(a.getIsbn(), b.getIsbn(), 1.0, "series");
                    continue;
                }
                if (a.getAuthor().equalsIgnoreCase(b.getAuthor())) {
                    graph.addEdge(a.getIsbn(), b.getIsbn(), 1.5, "author");
                    continue;
                }
                if (a.getSubcategory().equalsIgnoreCase(b.getSubcategory())) {
                    graph.addEdge(a.getIsbn(), b.getIsbn(), 3.0, "genre");
                }
            }
        }
        for (Book b : all) graph.addVertex(b.getIsbn());
    }

    private void seedFallback() {
        Book[] stubs = {
            new Book("9780441013593", "Dune", "Frank Herbert", "Fiction", "Science Fiction", "Dune Chronicles", true),
            new Book("9780593099322", "Dune Messiah", "Frank Herbert", "Fiction", "Science Fiction", "Dune Chronicles", true),
            new Book("9780553293357", "Foundation", "Isaac Asimov", "Fiction", "Science Fiction", "Foundation Series", true),
            new Book("9780553293371", "Foundation and Empire", "Isaac Asimov", "Fiction", "Science Fiction", "Foundation Series", true),
            new Book("9780441569595", "Neuromancer", "William Gibson", "Fiction", "Science Fiction", "", true),
            new Book("9780547928227", "The Hobbit", "J.R.R. Tolkien", "Fiction", "Fantasy", "", true),
            new Book("9780545010225", "Harry Potter", "J.K. Rowling", "Fiction", "Fantasy", "Harry Potter", true),
            new Book("9780545582971", "Harry Potter 2", "J.K. Rowling", "Fiction", "Fantasy", "Harry Potter", true),
            new Book("9780062693662", "Murder on the Orient Express", "Agatha Christie", "Fiction", "Mystery", "", true),
            new Book("9780062316097", "Sapiens", "Yuval Noah Harari", "Non-Fiction", "History", "", true),
            new Book("9780393317558", "Guns, Germs, and Steel", "Jared Diamond", "Non-Fiction", "History", "", true),
            new Book("9780553380163", "A Brief History of Time", "Stephen Hawking", "Non-Fiction", "Science", "", true),
            new Book("9780345539434", "Cosmos", "Carl Sagan", "Non-Fiction", "Science", "", true),
            new Book("9780132350884", "Clean Code", "Robert Martin", "Non-Fiction", "Technology", "", true),
            new Book("9780262033848", "Introduction to Algorithms", "Cormen", "Non-Fiction", "Technology", "", true),

            new Book("9780141439518", "Pride and Prejudice", "Jane Austen", "Fiction", "Classic Romance", "", true),
            new Book("9780141439587", "Emma", "Jane Austen", "Fiction", "Classic Romance", "", true),
            new Book("9780141439662", "Sense and Sensibility", "Jane Austen", "Fiction", "Classic Romance", "", true),
            new Book("9780141439808", "Mansfield Park", "Jane Austen", "Fiction", "Classic Romance", "", true),
            new Book("9780141439792", "Persuasion", "Jane Austen", "Fiction", "Classic Romance", "", true),
            new Book("9780141439471", "Northanger Abbey", "Jane Austen", "Fiction", "Classic Romance", "", true),

            new Book("9780439023481", "The Hunger Games", "Suzanne Collins", "Fiction", "Dystopian", "The Hunger Games", true),
            new Book("9780439023498", "Catching Fire", "Suzanne Collins", "Fiction", "Dystopian", "The Hunger Games", true),
            new Book("9780439023511", "Mockingjay", "Suzanne Collins", "Fiction", "Dystopian", "The Hunger Games", true),
            new Book("9781338635171", "The Ballad of Songbirds and Snakes", "Suzanne Collins", "Fiction", "Dystopian", "The Hunger Games", true),
            
            new Book("9780385737944", "The Maze Runner", "James Dashner", "Fiction", "Dystopian", "The Maze Runner", true),
            new Book("9780385738750", "The Scorch Trials", "James Dashner", "Fiction", "Dystopian", "The Maze Runner", true),
            new Book("9780385738774", "The Death Cure", "James Dashner", "Fiction", "Dystopian", "The Maze Runner", true),
            new Book("9780385742887", "The Kill Order", "James Dashner", "Fiction", "Dystopian", "The Maze Runner", true),
            new Book("9780553513097", "The Fever Code", "James Dashner", "Fiction", "Dystopian", "The Maze Runner", true)
        };
        for (Book b : stubs) {
            books.put(b.getIsbn(), b);
            tree.addBook(b);
            table.insert(b);
        }
        buildGraphEdges();
    }

    private void refreshAll() {
        refreshTreeView();
        refreshHashView();
        refreshGraphPanel();
        refreshDataTable();
        updateStats();
    }

    // ===== SIDEBAR =====
    private JPanel buildSidebar() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(200, 0));
        p.setBackground(BROWN_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        JLabel title = new JLabel("BOOK MANAGER");
        title.setForeground(BEIGE_LIGHT);
        title.setFont(new Font("Serif", Font.BOLD, 17));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Library System");
        sub.setForeground(BROWN_LIGHT);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(sub);
        p.add(Box.createVerticalStrut(30));

        RoundedButton dashBtn = new RoundedButton("Dashboard", new Color(41, 128, 185), new Color(52, 152, 219));
        RoundedButton treeBtn = new RoundedButton("Tree", new Color(39, 174, 96), new Color(46, 204, 113));
        RoundedButton hashBtn = new RoundedButton("Hash", new Color(41, 128, 185), new Color(52, 152, 219));
        RoundedButton graphBtn = new RoundedButton("Graph", new Color(142, 68, 173), new Color(155, 89, 182));
        RoundedButton dataBtn = new RoundedButton("Data", new Color(230, 126, 34), new Color(243, 156, 18));

        RoundedButton[] btns = {dashBtn, treeBtn, hashBtn, graphBtn, dataBtn};
        String[] names = {"Dashboard", "Tree", "Hash", "Graph", "Data"};

        for (int i = 0; i < btns.length; i++) {
            RoundedButton b = btns[i];
            String s = names[i];
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(175, 40));
            
            b.addActionListener(e -> {
                ((CardLayout) cards.getLayout()).show(cards, s);
                if (s.equals("Tree")) refreshTreeView();
                if (s.equals("Hash")) refreshHashView();
                if (s.equals("Graph")) { refreshGraphPanel(); graphPanel.clearHighlight(); }
                if (s.equals("Data")) refreshDataTable();
                if (s.equals("Dashboard")) updateStats();
            });
            p.add(b);
            p.add(Box.createVerticalStrut(10));
        }
        return p;
    }

    // ===== DASHBOARD =====
    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.setBackground(BEIGE_LIGHT);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BEIGE_LIGHT);
        JLabel w = new JLabel("Welcome to Book Manager");
        w.setFont(new Font("Serif", Font.BOLD, 26));
        w.setForeground(BROWN_DARK);
        JLabel s = new JLabel("Library Book Management and Recommendation System");
        s.setFont(new Font("SansSerif", Font.PLAIN, 14));
        s.setForeground(BLUE_DARK);
        header.add(w);
        header.add(Box.createVerticalStrut(4));
        header.add(s);
        p.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(BEIGE_LIGHT);

        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 10));
        stats.setBackground(BEIGE_LIGHT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        booksLabel = new JLabel("0", SwingConstants.CENTER);
        booksLabel.setFont(new Font("Serif", Font.BOLD, 30));
        booksLabel.setForeground(BROWN_DARK);

        categoriesLabel = new JLabel("0", SwingConstants.CENTER);
        categoriesLabel.setFont(new Font("Serif", Font.BOLD, 30));
        categoriesLabel.setForeground(BLUE_DARK);

        edgesLabel = new JLabel("0", SwingConstants.CENTER);
        edgesLabel.setFont(new Font("Serif", Font.BOLD, 30));
        edgesLabel.setForeground(BROWN_MID);

        stats.add(makeStatCard("📚", "Books", booksLabel));
        stats.add(makeStatCard("📁", "Categories", categoriesLabel));
        stats.add(makeStatCard("🔗", "Connections", edgesLabel));

        center.add(stats);
        center.add(Box.createVerticalStrut(20));

        JPanel searchPanel = new JPanel(new BorderLayout(10, 8));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BLUE_MID, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        JLabel sl = new JLabel("🔍 Universal Search (ISBN, Title, Author, or Series)");
        sl.setFont(new Font("SansSerif", Font.BOLD, 13));
        sl.setForeground(BROWN_DARK);
        searchPanel.add(sl, BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(Color.WHITE);
        quickSearch = new JTextField();
        quickSearch.setFont(new Font("SansSerif", Font.PLAIN, 14));
        quickSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BROWN_LIGHT, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        
        RoundedButton searchBtn = new RoundedButton("Search", new Color(41, 128, 185), new Color(52, 152, 219));
        searchBtn.setPreferredSize(new Dimension(100, 30));
        
        row.add(quickSearch, BorderLayout.CENTER);
        row.add(searchBtn, BorderLayout.EAST);
        searchPanel.add(row, BorderLayout.CENTER);

        center.add(searchPanel);
        center.add(Box.createVerticalStrut(15));

        JPanel resPanel = new JPanel(new BorderLayout());
        resPanel.setBackground(Color.WHITE);
        resPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BROWN_LIGHT, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel rl = new JLabel("Results");
        rl.setFont(new Font("SansSerif", Font.BOLD, 13));
        rl.setForeground(BROWN_DARK);
        resPanel.add(rl, BorderLayout.NORTH);

        resultsArea = new JTextArea(10, 60);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultsArea.setBackground(BEIGE_LIGHT);
        resultsArea.setForeground(TEXT_DARK);
        resultsArea.setText("[ Type above to search. Results will appear here. ]");
        resultsArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        resPanel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        center.add(resPanel);
        center.add(Box.createVerticalStrut(15));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setBackground(BEIGE_LIGHT);

        RoundedButton addBtn = new RoundedButton("➕ Add New Book", new Color(39, 174, 96), new Color(46, 204, 113));
        addBtn.setPreferredSize(new Dimension(160, 35));
        
        RoundedButton viewBtn = new RoundedButton("📊 View All Books", new Color(41, 128, 185), new Color(52, 152, 219));
        viewBtn.setPreferredSize(new Dimension(160, 35));
        
        RoundedButton browseBtn = new RoundedButton("🌳 Browse Categories", new Color(39, 174, 96), new Color(46, 204, 113));
        browseBtn.setPreferredSize(new Dimension(180, 35));
        
        RoundedButton graphBtn = new RoundedButton("🗺️ View Graph", new Color(142, 68, 173), new Color(155, 89, 182));
        graphBtn.setPreferredSize(new Dimension(160, 35));

        actions.add(addBtn);
        actions.add(viewBtn);
        actions.add(browseBtn);
        actions.add(graphBtn);
        center.add(actions);
        center.add(Box.createVerticalGlue());

        p.add(center, BorderLayout.CENTER);

        ActionListener go = e -> universalSearch(quickSearch.getText());
        searchBtn.addActionListener(go);
        quickSearch.addActionListener(go);
        addBtn.addActionListener(e -> ((CardLayout) cards.getLayout()).show(cards, "Data"));
        viewBtn.addActionListener(e -> ((CardLayout) cards.getLayout()).show(cards, "Data"));
        browseBtn.addActionListener(e -> {
            ((CardLayout) cards.getLayout()).show(cards, "Tree");
            refreshTreeView();
        });
        graphBtn.addActionListener(e -> {
            ((CardLayout) cards.getLayout()).show(cards, "Graph");
            refreshGraphPanel();
        });
        return p;
    }

    private JPanel makeStatCard(String icon, String label, JLabel value) {
        JPanel c = new JPanel();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BLUE_MID, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel i = new JLabel(icon, SwingConstants.CENTER);
        i.setFont(new Font("SansSerif", Font.PLAIN, 22));
        i.setAlignmentX(Component.CENTER_ALIGNMENT);

        value.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel l = new JLabel(label, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(BLUE_DARK);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);

        c.add(i);
        c.add(Box.createVerticalStrut(3));
        c.add(value);
        c.add(Box.createVerticalStrut(3));
        c.add(l);
        return c;
    }

    private void updateStats() {
        if (booksLabel == null) return;
        booksLabel.setText(String.valueOf(books.size()));
        categoriesLabel.setText(String.valueOf(tree.getRoot().getChildren().size()));
        edgesLabel.setText(String.valueOf(graph.edgeCount()));
    }

    // ===== UNIVERSAL SEARCH =====
    private void universalSearch(String query) {
        query = query.trim().replace("-", "");
        if (query.isEmpty()) return;
        resultsArea.setText("");

        Book byIsbn = table.search(query);
        if (byIsbn != null) {
            resultsArea.append("📖 EXACT MATCH (Hash Table):\n");
            resultsArea.append("  " + byIsbn + "\n");
            resultsArea.append("  Bucket index: " + table.hash(query) + "\n");
            resultsArea.append("  Category: " + byIsbn.getCategory() + " → " + byIsbn.getSubcategory() + "\n");
            if (!byIsbn.getSeries().isEmpty())
                resultsArea.append("  Series: " + byIsbn.getSeries() + "\n");
            resultsArea.append("\n");
            appendRecommendations(byIsbn);
            return;
        }

        TreeNode byTitle = tree.searchByTitle(query);
        if (byTitle != null) {
            resultsArea.append("📖 MATCH BY TITLE (Tree):\n");
            resultsArea.append("  " + byTitle.getName() + "\n");
            resultsArea.append("  Tree Path: " + tree.getPath(byTitle) + "\n\n");
            Book b = books.get(byTitle.getIsbn());
            if (b != null) appendRecommendations(b);
            return;
        }

        List<Book> seriesMatches = new ArrayList<>();
        for (Book b : books.values())
            if (!b.getSeries().isEmpty()
                    && b.getSeries().toLowerCase().contains(query.toLowerCase()))
                seriesMatches.add(b);
        if (!seriesMatches.isEmpty()) {
            resultsArea.append("📖 BOOKS IN SERIES matching '" + query + "':\n");
            for (Book b : seriesMatches)
                resultsArea.append("  • " + b + "  (" + b.getSeries() + ")\n");
            return;
        }

        boolean found = false;
        StringBuilder sb = new StringBuilder();
        for (Book b : books.values()) {
            if (b.getAuthor().toLowerCase().contains(query.toLowerCase())) {
                sb.append("  • ").append(b).append("\n");
                found = true;
            }
        }
        if (found) { resultsArea.setText("📖 MATCHES BY AUTHOR:\n" + sb); return; }

        found = false;
        sb = new StringBuilder();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(query.toLowerCase())) {
                sb.append("  • ").append(b).append("\n");
                found = true;
            }
        }
        if (found) { resultsArea.setText("📖 SUGGESTIONS (partial title match):\n" + sb); return; }

        resultsArea.setText("❌ No results found for: " + query
                + "\nTry searching by ISBN, title, author, or series.");
    }

    private void appendRecommendations(Book source) {
        List<String> recs = graph.neighbors(source.getIsbn());
        if (recs.isEmpty()) {
            resultsArea.append("(No recommendations — this book is isolated in the graph.)\n");
            return;
        }
        resultsArea.append("💡 SIMILAR BOOKS (Graph):\n");
        for (String isbn : recs) {
            Book r = books.get(isbn);
            if (r == null) continue;
            String reason = "Same genre";
            String type = graph.edgeType(source.getIsbn(), isbn);
            if ("series".equals(type)) reason = "Same series";
            else if ("author".equals(type)) reason = "Same author";
            resultsArea.append("  • " + r + "  [" + reason + "]\n");
        }
    }

    // ===== TREE PANEL =====
    private JPanel buildTreePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(BEIGE_LIGHT);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(BEIGE_LIGHT);

        RoundedButton pre = new RoundedButton("Preorder", new Color(39, 174, 96), new Color(46, 204, 113));
        pre.setPreferredSize(new Dimension(100, 30));
        
        RoundedButton lvl = new RoundedButton("Level-order", new Color(39, 174, 96), new Color(46, 204, 113));
        lvl.setPreferredSize(new Dimension(110, 30));
        
        RoundedButton srch = new RoundedButton("Search Title", new Color(39, 174, 96), new Color(46, 204, 113));
        srch.setPreferredSize(new Dimension(110, 30));
        
        treeSearchField = new JTextField(12);
        treeSearchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BROWN_LIGHT, 1),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));

        top.add(pre);
        top.add(lvl);
        top.add(new JLabel("Title:"));
        top.add(treeSearchField);
        top.add(srch);
        p.add(top, BorderLayout.NORTH);

        treeRoot = new DefaultMutableTreeNode("Library");
        treeModel = new DefaultTreeModel(treeRoot);
        JTree jtree = new JTree(treeModel);
        jtree.setBackground(Color.WHITE);
        jtree.setFont(new Font("SansSerif", Font.PLAIN, 12));

        traversalArea = new JTextArea(15, 35);
        traversalArea.setEditable(false);
        traversalArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        traversalArea.setBackground(BEIGE_LIGHT);
        traversalArea.setForeground(TEXT_DARK);

        JPanel split = new JPanel(new GridLayout(1, 2, 10, 10));
        split.setBackground(BEIGE_LIGHT);
        split.add(new JScrollPane(jtree));
        split.add(new JScrollPane(traversalArea));
        p.add(split, BorderLayout.CENTER);

        pre.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("PREORDER:\n");
            tree.preorder(tree.getRoot(), sb, 0);
            traversalArea.setText(sb.toString());
        });
        lvl.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("LEVEL-ORDER:\n");
            tree.levelOrder(sb);
            traversalArea.setText(sb.toString());
        });
        srch.addActionListener(e -> {
            String q = treeSearchField.getText().trim();
            TreeNode n = tree.searchByTitle(q);
            if (n != null)
                traversalArea.setText("FOUND: " + n.getName() + " [" + n.getIsbn() + "]\nPath: "
                        + tree.getPath(n));
            else
                traversalArea.setText("Not found: " + q);
        });
        return p;
    }

    private void refreshTreeView() {
        treeRoot.removeAllChildren();
        convert(tree.getRoot(), treeRoot);
        treeModel.reload();
        JTree t = findJTree(this);
        if (t != null) for (int i = 0; i < t.getRowCount(); i++) t.expandRow(i);
    }

    private void convert(TreeNode s, DefaultMutableTreeNode d) {
        for (TreeNode c : s.getChildren()) {
            String label = c.getName();
            if (c.getIsbn() != null) label += " [" + c.getIsbn() + "]";
            else if (c.getType().equals("Series")) label += " (series)";
            DefaultMutableTreeNode ch = new DefaultMutableTreeNode(label);
            d.add(ch);  
            convert(c, ch);
        }
    }

    private JTree findJTree(Container c) {
        for (Component x : c.getComponents()) {
            if (x instanceof JTree) return (JTree) x;
            if (x instanceof Container) {
                JTree r = findJTree((Container) x);
                if (r != null) return r;
            }
        }
        return null;
    }

    // ===== HASH PANEL =====
    private JPanel buildHashPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(BEIGE_LIGHT);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(BEIGE_LIGHT);
        top.add(new JLabel("Search by ISBN:"));
        hashSearch = new JTextField(15);
        hashSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BROWN_LIGHT, 1),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
            
        RoundedButton go = new RoundedButton("Lookup", new Color(41, 128, 185), new Color(52, 152, 219));
        go.setPreferredSize(new Dimension(100, 30));
        
        top.add(hashSearch);
        top.add(go);
        p.add(top, BorderLayout.NORTH);

        hashArea = new JTextArea();
        hashArea.setEditable(false);
        hashArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        hashArea.setBackground(BEIGE_LIGHT);
        hashArea.setForeground(TEXT_DARK);
        p.add(new JScrollPane(hashArea), BorderLayout.CENTER);

        go.addActionListener(e -> {
            String id = hashSearch.getText().trim().replace("-", "");
            refreshHashView();
            Book b = table.search(id);
            hashArea.append("\n>> " + (b != null
                ? "FOUND: " + b + " (bucket " + table.hash(id) + ")"
                : "NOT FOUND: " + id));
        });
        return p;
    }

    private void refreshHashView() {
        hashArea.setText("HASH TABLE (size " + HashTable.SIZE
            + ", separate chaining)\n\n" + table.dump());
    }

    // ===== GRAPH PANEL =====
    private JPanel buildGraphPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(BEIGE_LIGHT);

        // TOP TOOLBAR (Two Rows to ensure buttons fit)
        JPanel topWrapper = new JPanel(new GridLayout(2, 1, 5, 5));
        topWrapper.setBackground(BEIGE_LIGHT);

        // Row 1: Algorithms
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.setBackground(BEIGE_LIGHT);
        
        RoundedButton bfs = new RoundedButton("BFS", new Color(142, 68, 173), new Color(155, 89, 182));
        bfs.setPreferredSize(new Dimension(70, 30));
        
        RoundedButton dfs = new RoundedButton("DFS", new Color(142, 68, 173), new Color(155, 89, 182));
        dfs.setPreferredSize(new Dimension(70, 30));
        
        RoundedButton sp  = new RoundedButton("Shortest Path", new Color(142, 68, 173), new Color(155, 89, 182));
        sp.setPreferredSize(new Dimension(110, 30));
        
        RoundedButton conn = new RoundedButton("Connections", new Color(142, 68, 173), new Color(155, 89, 182));
        conn.setPreferredSize(new Dimension(110, 30));

        row1.add(bfs);
        row1.add(dfs);
        row1.add(sp);
        row1.add(conn);

        // Row 2: Dropdowns and Zoom
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.setBackground(BEIGE_LIGHT);

        row2.add(new JLabel("Start:"));
        startCombo = new JComboBox<>();
        startCombo.setPreferredSize(new Dimension(150, 25));
        row2.add(startCombo);

        row2.add(new JLabel("End:"));
        endCombo = new JComboBox<>();
        endCombo.setPreferredSize(new Dimension(150, 25));
        row2.add(endCombo);

        row2.add(Box.createHorizontalStrut(15)); // Spacer

        RoundedButton zoomIn = new RoundedButton("➕", new Color(52, 73, 94), new Color(44, 62, 80));
        zoomIn.setPreferredSize(new Dimension(45, 30));
        
        RoundedButton zoomOut = new RoundedButton("➖", new Color(52, 73, 94), new Color(44, 62, 80));
        zoomOut.setPreferredSize(new Dimension(45, 30));
        
        RoundedButton resetZoom = new RoundedButton("Reset", new Color(52, 73, 94), new Color(44, 62, 80));
        resetZoom.setPreferredSize(new Dimension(60, 30));

        row2.add(zoomIn);
        row2.add(zoomOut);
        row2.add(resetZoom);

        topWrapper.add(row1);
        topWrapper.add(row2);
        p.add(topWrapper, BorderLayout.NORTH);

        graphPanel = new GraphPanel();
        p.add(graphPanel, BorderLayout.CENTER); 

        graphResultArea = new JTextArea(6, 40);
        graphResultArea.setEditable(false);
        graphResultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        graphResultArea.setBackground(BEIGE_LIGHT);
        graphResultArea.setForeground(TEXT_DARK);
        p.add(new JScrollPane(graphResultArea), BorderLayout.SOUTH);

        // Zoom Actions
        zoomIn.addActionListener(e -> { 
            graphPanel.zoom += 0.15; 
            graphPanel.repaint(); 
        });
        
        zoomOut.addActionListener(e -> { 
            if (graphPanel.zoom > 0.1) {
                graphPanel.zoom -= 0.15; 
                graphPanel.repaint(); 
            }
        });
        
        resetZoom.addActionListener(e -> { 
            graphPanel.zoom = 1.0; 
            graphPanel.repaint(); 
        });

        bfs.addActionListener(e -> {
            String title = (String) startCombo.getSelectedItem();
            if (title != null) {
                String isbn = getIsbnFromTitle(title);
                graphResultArea.setText("BFS from " + title + ":\n" + formatPath(graph.bfs(isbn)));
            }
            graphPanel.clearHighlight();
        });
        dfs.addActionListener(e -> {
            String title = (String) startCombo.getSelectedItem();
            if (title != null) {
                String isbn = getIsbnFromTitle(title);
                graphResultArea.setText("DFS from " + title + ":\n" + formatPath(graph.dfs(isbn)));
            }
            graphPanel.clearHighlight();
        });
        sp.addActionListener(e -> {
            String startTitle = (String) startCombo.getSelectedItem();
            String endTitle = (String) endCombo.getSelectedItem();
            if (startTitle == null || endTitle == null) return;
            
            String a = getIsbnFromTitle(startTitle);
            String b = getIsbnFromTitle(endTitle);
            
            List<String> path = graph.shortestPath(a, b);
            if (path.isEmpty()) {
                graphResultArea.setText("No path between " + startTitle + " and " + endTitle);
                graphPanel.clearHighlight();
            } else {
                graphResultArea.setText("Shortest path:\n" + formatPath(path));
                graphPanel.setHighlight(path);
            }
        });
        
        conn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("ALL CONNECTIONS:\n\n");
            for (String isbn : graph.getVertices()) {
                List<String> nb = graph.neighbors(isbn);
                if (nb.isEmpty()) continue;
                
                Book b = books.get(isbn);
                String title = (b != null) ? b.getTitle() : isbn;
                
                sb.append(title).append(" connects to:\n");
                for (String neighborIsbn : nb) {
                    Book nbBook = books.get(neighborIsbn);
                    String neighborTitle = (nbBook != null) ? nbBook.getTitle() : neighborIsbn;
                    String type = graph.edgeType(isbn, neighborIsbn);
                    sb.append("  → ").append(neighborTitle)
                      .append("  [").append(type).append("]\n");
                }
                sb.append("\n");
            }
            graphResultArea.setText(sb.toString());
            graphPanel.clearHighlight();
        });
        return p;
    }

    private String getIsbnFromTitle(String title) {
        for (Book b : books.values()) {
            if (b.getTitle().equals(title)) return b.getIsbn();
        }
        return "";
    }

    private String formatPath(List<String> isbnPath) {
        List<String> titles = new ArrayList<>();
        for (String isbn : isbnPath) {
            Book b = books.get(isbn);
            if (b != null) titles.add(b.getTitle());
            else titles.add(isbn);
        }
        return String.join(" → ", titles);
    }

    private void refreshGraphPanel() {
        startCombo.removeAllItems();
        endCombo.removeAllItems();
        for (String s : graph.getVertices()) {
            Book b = books.get(s);
            if (b != null) {
                startCombo.addItem(b.getTitle());
                endCombo.addItem(b.getTitle());
            }
        }
        graphPanel.repaint();
    }

    // ===== DATA PANEL =====
    private JPanel buildDataPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(BEIGE_LIGHT);

        tableModel = new DefaultTableModel(
            new String[]{"ISBN", "Title", "Author", "Category", "Subcategory", "Series"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(22);
        bookTable.setBackground(Color.WHITE);
        bookTable.setGridColor(BEIGE_MID);
        bookTable.getTableHeader().setBackground(BROWN_MID);
        bookTable.getTableHeader().setForeground(BEIGE_LIGHT);
        p.add(new JScrollPane(bookTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BEIGE_LIGHT);
        form.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BROWN_MID),
            "Add / Update Book", 0, 0,
            new Font("Serif", Font.BOLD, 14), BROWN_DARK));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 3, 3, 3);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        isbnF = new JTextField(15);
        titleF = new JTextField(15);
        authorF = new JTextField(15);
        subF = new JTextField(15);
        seriesF = new JTextField(15);
        catF = new JComboBox<>();
        for (String c : new String[]{"Fiction", "Non-Fiction", "Reference"}) catF.addItem(c);

        int y = 0;
        g.gridx = 0; g.gridy = y; form.add(new JLabel("ISBN:"), g);
        g.gridx = 1; form.add(isbnF, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Title:"), g);
        g.gridx = 1; form.add(titleF, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Author:"), g);
        g.gridx = 1; form.add(authorF, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Category:"), g);
        g.gridx = 1; form.add(catF, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Subcategory:"), g);
        g.gridx = 1; form.add(subF, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Series (optional):"), g);
        g.gridx = 1; form.add(seriesF, g);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btns.setBackground(BEIGE_LIGHT);
        
        RoundedButton add = new RoundedButton("Add Book", new Color(39, 174, 96), new Color(46, 204, 113));
        add.setPreferredSize(new Dimension(110, 35));
        
        RoundedButton update = new RoundedButton("Update Selected", new Color(41, 128, 185), new Color(52, 152, 219));
        update.setPreferredSize(new Dimension(130, 35));
        
        RoundedButton delete = new RoundedButton("Delete Selected", new Color(192, 57, 43), new Color(231, 76, 60));
        delete.setPreferredSize(new Dimension(130, 35));
        
        RoundedButton clear = new RoundedButton("Clear Form", new Color(127, 140, 141), new Color(149, 165, 166));
        clear.setPreferredSize(new Dimension(100, 35));

        btns.add(add);
        btns.add(update);
        btns.add(delete);
        btns.add(clear);
        
        g.gridx = 0; g.gridy = ++y; g.gridwidth = 2; form.add(btns, g);

        dataLog = new JTextArea(4, 50);
        dataLog.setEditable(false);
        dataLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dataLog.setBackground(BEIGE_LIGHT);
        dataLog.setForeground(TEXT_DARK);
        g.gridy = ++y; form.add(new JScrollPane(dataLog), g);

        p.add(form, BorderLayout.SOUTH);

        bookTable.getSelectionModel().addListSelectionListener(e -> {
            int r = bookTable.getSelectedRow();
            if (r >= 0) {
                isbnF.setText((String) tableModel.getValueAt(r, 0));
                titleF.setText((String) tableModel.getValueAt(r, 1));
                authorF.setText((String) tableModel.getValueAt(r, 2));
                catF.setSelectedItem(tableModel.getValueAt(r, 3));
                subF.setText((String) tableModel.getValueAt(r, 4));
                seriesF.setText((String) tableModel.getValueAt(r, 5));
                isbnF.setEditable(false);
            }
        });

        add.addActionListener(e -> {
            String isbn = isbnF.getText().trim().replace("-", "");
            String title = titleF.getText().trim();
            String author = authorF.getText().trim();
            String cat = (String) catF.getSelectedItem();
            String sub = subF.getText().trim();
            String series = seriesF.getText().trim();
            
            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty() || sub.isEmpty()) {
                dataLog.append("ERROR: All fields required (series optional).\n");
                JOptionPane.showMessageDialog(BookManager.this, "Please fill in all required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (books.containsKey(isbn)) {
                dataLog.append("ERROR: ISBN " + isbn + " already exists.\n");
                JOptionPane.showMessageDialog(BookManager.this, "A book with this ISBN already exists!", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Book b = new Book(isbn, title, author, cat, sub, series, true);
            books.put(isbn, b);
            tree.addBook(b);
            table.insert(b);
            rebuildGraphEdges();
            
            dataLog.append("SUCCESS: Added -> " + b + "\n");
            JOptionPane.showMessageDialog(BookManager.this, "Book successfully added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshAll();
        });

        update.addActionListener(e -> {
            String isbn = isbnF.getText().trim();
            Book old = books.get(isbn);
            
            if (old == null) { 
                dataLog.append("ERROR: No book selected to update.\n"); 
                JOptionPane.showMessageDialog(BookManager.this, "Please select a book from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
                return; 
            }

            int confirm = JOptionPane.showConfirmDialog(BookManager.this, 
                "Are you sure you want to update this book?\n" + old.getTitle(), 
                "Confirm Update", JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                old.setTitle(titleF.getText().trim());
                old.setAuthor(authorF.getText().trim());
                old.setCategory((String) catF.getSelectedItem());
                old.setSubcategory(subF.getText().trim());
                old.setSeries(seriesF.getText().trim());

                tree = new BookTree();
                for (Book b : books.values()) tree.addBook(b);
                rebuildGraphEdges();

                dataLog.append("SUCCESS: Updated -> " + old + "\n");
                JOptionPane.showMessageDialog(BookManager.this, "Book successfully updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshAll();
            }
        });

        delete.addActionListener(e -> {
            String isbn = isbnF.getText().trim();
            if (!books.containsKey(isbn)) { 
                dataLog.append("ERROR: No book selected to delete.\n"); 
                JOptionPane.showMessageDialog(BookManager.this, "Please select a book from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
                return; 
            }
            
            Book b = books.get(isbn);
            int confirm = JOptionPane.showConfirmDialog(BookManager.this, 
                "Are you sure you want to DELETE this book?\n\n" + b.getTitle() + "\nThis action cannot be undone.", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                books.remove(isbn);
                tree.removeBook(isbn);
                table.delete(isbn);
                graph = new Graph();
                rebuildGraphEdges();
                
                dataLog.append("SUCCESS: Deleted -> " + b + "\n");
                JOptionPane.showMessageDialog(BookManager.this, "Book successfully deleted!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshAll();
            }
        });

        clear.addActionListener(e -> {
            clearForm();
            dataLog.append("Form cleared.\n");
        });

        return p;
    }

    private void rebuildGraphEdges() {
        graph = new Graph();
        buildGraphEdges();
        graphPanel.clearHighlight();
    }

    private void clearForm() {
        isbnF.setText(""); titleF.setText(""); authorF.setText(""); subF.setText(""); seriesF.setText("");
        isbnF.setEditable(true);
        bookTable.clearSelection();
    }

    private void refreshDataTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        for (Book b : books.values())
            tableModel.addRow(new Object[]{
                b.getIsbn(), b.getTitle(), b.getAuthor(),
                b.getCategory(), b.getSubcategory(), b.getSeries()});
    }

    // ===== GRAPH DRAWING =====
    class GraphPanel extends JPanel {
        Map<String, Point2D.Double> pos = new HashMap<>();
        List<String> highlightPath = new ArrayList<>();
        double zoom = 1.0; 

        GraphPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(BROWN_MID));
        }

        void setHighlight(List<String> path) {
            highlightPath = new ArrayList<>(path);
            repaint();
        }

        void clearHighlight() {
            highlightPath.clear();
            repaint();
        }

        void computePositions() {
            List<String> v = new ArrayList<>(graph.getVertices());
            int n = v.size();
            if (n == 0) return;
            
            int w = getWidth(), h = getHeight();
            if (w < 100 || h < 100) return;
            
            double cx = w / 2.0; 
            double cy = h / 2.0;
            
            double baseRadius = Math.min(w, h) / 2.0 - 50; 
            double r = baseRadius * zoom;
            
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n - Math.PI / 2;
                pos.put(v.get(i), new Point2D.Double(cx + r * Math.cos(a), cy + r * Math.sin(a)));
            }
        }

        private boolean isEdgeInPath(String a, String b) {
            for (int i = 0; i + 1 < highlightPath.size(); i++) {
                String x = highlightPath.get(i);
                String y = highlightPath.get(i + 1);
                if ((x.equals(a) && y.equals(b)) || (x.equals(b) && y.equals(a)))
                    return true;
            }
            return false;
        }

        private Color colorForEdge(String u, String nb) {
            String type = graph.edgeType(u, nb);
            if ("series".equals(type)) return new Color(46, 125, 50);
            if ("author".equals(type)) return new Color(121, 85, 72);
            if ("genre".equals(type))  return new Color(100, 149, 237);
            return BROWN_LIGHT;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            computePositions();

            Set<String> drawn = new HashSet<>();
            for (String u : graph.getVertices()) {
                Point2D.Double pu = pos.get(u);
                if (pu == null) continue;
                for (String nb : graph.neighbors(u)) {
                    String key = u.compareTo(nb) < 0 ? u + "|" + nb : nb + "|" + u;
                    if (!drawn.add(key)) continue;
                    Point2D.Double pv = pos.get(nb);
                    if (pv == null) continue;

                    boolean onPath = isEdgeInPath(u, nb);
                    
                    if (onPath) {
                        g.setColor(GOLD);
                        g.setStroke(new BasicStroke(3)); 
                    } else {
                        g.setColor(colorForEdge(u, nb));
                        g.setStroke(new BasicStroke(1.2f)); 
                    }
                    g.drawLine((int) pu.x, (int) pu.y, (int) pv.x, (int) pv.y);
                    g.setStroke(new BasicStroke(1));
                }
            }

            int fontSize = (int) Math.max(9, 11 * zoom); 
            g.setFont(new Font("SansSerif", Font.PLAIN, fontSize)); 
            FontMetrics fm = g.getFontMetrics();
            
            for (Map.Entry<String, Point2D.Double> en : pos.entrySet()) {
                Point2D.Double p = en.getValue();
                Book b = books.get(en.getKey());
                String label = b != null ? b.getTitle() : en.getKey();
                
                if (zoom < 0.6 && label.length() > 8) label = label.substring(0, 7) + "...";
                else if (label.length() > 15) label = label.substring(0, 13) + "...";
                
                boolean onPath = highlightPath.contains(en.getKey());
                
                int nodeRadius = (int) Math.max(5, 12 * zoom);
                
                g.setColor(onPath ? new Color(255, 200, 0) : BLUE_MID);
                g.fillOval((int) p.x - nodeRadius, (int) p.y - nodeRadius, nodeRadius * 2, nodeRadius * 2); 
                g.setColor(BROWN_DARK);
                g.drawOval((int) p.x - nodeRadius, (int) p.y - nodeRadius, nodeRadius * 2, nodeRadius * 2);
                
                int tw = fm.stringWidth(label);
                g.setColor(TEXT_DARK);
                g.drawString(label, (int) p.x - tw / 2, (int) p.y + nodeRadius + 15); 
            }

            drawLegend(g);
        }

        private void drawLegend(Graphics2D g) {
            int x = 20, y = 30;
            int lineH = 22;

            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(new Color(60, 60, 60));
            g.drawString("Legend:", x, y);
            y += lineH;

            g.setColor(new Color(46, 125, 50));
            g.setStroke(new BasicStroke(3));
            g.drawLine(x, y - 4, x + 20, y - 4);
            g.setColor(new Color(60, 60, 60));
            g.setStroke(new BasicStroke(1));
            g.drawString("Same series", x + 25, y);
            y += lineH;

            g.setColor(new Color(121, 85, 72));
            g.setStroke(new BasicStroke(3));
            g.drawLine(x, y - 4, x + 20, y - 4);
            g.setColor(new Color(60, 60, 60));
            g.setStroke(new BasicStroke(1));
            g.drawString("Same author", x + 25, y);
            y += lineH;
            
            g.setColor(new Color(100, 149, 237));
            g.setStroke(new BasicStroke(3));
            g.drawLine(x, y - 4, x + 20, y - 4);
            g.setColor(new Color(60, 60, 60));
            g.setStroke(new BasicStroke(1));
            g.drawString("Same genre", x + 25, y);
            y += lineH;

            g.setColor(GOLD);
            g.setStroke(new BasicStroke(3));
            g.drawLine(x, y - 4, x + 20, y - 4);
            g.setColor(new Color(60, 60, 60));
            g.setStroke(new BasicStroke(1));
            g.drawString("Shortest path", x + 25, y);
        }
    }
}