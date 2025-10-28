package libraryManagement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.stream.IntStream;

class Book {
    String title, author;
    boolean isBorrowed;

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
        this.isBorrowed = false;
    }
}

class Library {
    ArrayList<Book> books = new ArrayList<>();

    public void addBook(Book book) {
        books.add(book);
    }

    public boolean borrowBook(int index) {
        if (index >= 0 && index < books.size() && !books.get(index).isBorrowed) {
            books.get(index).isBorrowed = true;
            return true;
        }
        return false;
    }

    public boolean returnBook(int index) {
        if (index >= 0 && index < books.size() && books.get(index).isBorrowed) {
            books.get(index).isBorrowed = false;
            return true;
        }
        return false;
    }

    public ArrayList<Book> getBooks() {
        return books;
    }
}

public class Main extends JFrame {
    Library library = new Library();
    JPanel booksPanel;
    JTextField searchField;

    public Main() {
        // Sample books
        IntStream.range(0, 6).forEach(i -> library.addBook(
                new Book(
                        i == 0 ? "The Midnight Library"
                                : i == 1 ? "Dune"
                                        : i == 2 ? "Atomic Habits"
                                                : i == 3 ? "Project Hail Mary"
                                                        : i == 4 ? "Educated" : "The Song of Achilles",
                        i == 0 ? "Matt Haig"
                                : i == 1 ? "Frank Herbert"
                                        : i == 2 ? "James Clear"
                                                : i == 3 ? "Andy Weir"
                                                        : i == 4 ? "Tara Westover" : "Madeline Miller")));

        setTitle("Library Management System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(72, 61, 139));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("Library");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        sidebar.add(logo);

        JButton homeBtn = createSidebarButton("Home");
        JButton addBtn = createSidebarButton("Add Book");
        sidebar.add(homeBtn);
        sidebar.add(addBtn);

        add(sidebar, BorderLayout.WEST);

        // Top bar
        JPanel topBar = new JPanel();
        topBar.setBackground(new Color(123, 104, 238));
        topBar.setPreferredSize(new Dimension(0, 80));
        topBar.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));

        JLabel title = new JLabel("Library Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        topBar.add(title);

        searchField = new JTextField(30);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topBar.add(searchField);

        add(topBar, BorderLayout.NORTH);

        booksPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 20, 20));
        booksPanel.setBackground(new Color(245, 245, 245));

        // important: let it stretch horizontally to the viewport width
        JScrollPane scrollPane = new JScrollPane(booksPanel);
        scrollPane.getViewport().setBackground(new Color(245, 245, 245));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // fix wrapping inside scrollpane
        booksPanel.setPreferredSize(new Dimension(scrollPane.getViewport().getWidth(), 0));
        scrollPane.getViewport().addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                booksPanel.setPreferredSize(new Dimension(scrollPane.getViewport().getWidth(), 0));
                booksPanel.revalidate();
            }
        });

        add(scrollPane, BorderLayout.CENTER);

        renderBooks(library.getBooks());

        // Search
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String query = searchField.getText().toLowerCase();
                ArrayList<Book> filtered = new ArrayList<>();
                for (Book b : library.getBooks()) {
                    if (b.title.toLowerCase().contains(query) || b.author.toLowerCase().contains(query) ||
                            (b.isBorrowed ? "borrowed" : "available").contains(query))
                        filtered.add(b);
                }
                renderBooks(filtered);
            }
        });

        addBtn.addActionListener(e -> showAddBookPanel());
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(new Color(106, 90, 205));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(btn.getBackground().brighter());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(106, 90, 205));
            }
        });
        return btn;
    }

    private void renderBooks(ArrayList<Book> books) {
        booksPanel.removeAll();
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            JPanel card = new JPanel();
            card.setPreferredSize(new Dimension(250, 150));
            card.setBackground(Color.WHITE);
            card.setLayout(new BorderLayout());
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));

            JLabel title = new JLabel("<html><b>" + b.title + "</b></html>");
            title.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            JLabel author = new JLabel("by " + b.author);
            JLabel status = new JLabel(b.isBorrowed ? "Borrowed" : "Available");
            status.setForeground(b.isBorrowed ? Color.RED : new Color(34, 139, 34));
            JPanel info = new JPanel(new GridLayout(3, 1));
            info.setOpaque(false);
            info.add(title);
            info.add(author);
            info.add(status);
            card.add(info, BorderLayout.CENTER);

            JPanel btnPanel = new JPanel();
            btnPanel.setOpaque(false);
            JButton borrowBtn = new JButton("Borrow");
            JButton returnBtn = new JButton("Return");
            styleCardButton(borrowBtn, new Color(72, 61, 139));
            styleCardButton(returnBtn, new Color(123, 104, 238));

            int index = i;
            borrowBtn.addActionListener(e -> {
                if (library.borrowBook(index))
                    renderBooks(library.getBooks());
            });
            returnBtn.addActionListener(e -> {
                if (library.returnBook(index))
                    renderBooks(library.getBooks());
            });

            btnPanel.add(borrowBtn);
            btnPanel.add(returnBtn);
            card.add(btnPanel, BorderLayout.SOUTH);

            booksPanel.add(card);
        }
        booksPanel.revalidate();
        booksPanel.repaint();
    }

    private void styleCardButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.brighter());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
    }

    private void showAddBookPanel() {
        JDialog dialog = new JDialog(this, "Add New Book", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(72, 61, 139));

        JPanel content = new JPanel();
        content.setBackground(new Color(106, 90, 205));
        content.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLbl = new JLabel("Title:");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(Color.WHITE);
        JTextField titleField = new JTextField(20);
        styleTextField(titleField);

        JLabel authorLbl = new JLabel("Author:");
        authorLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        authorLbl.setForeground(Color.WHITE);
        JTextField authorField = new JTextField(20);
        styleTextField(authorField);

        gbc.gridx = 0;
        gbc.gridy = 0;
        content.add(titleLbl, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        content.add(titleField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        content.add(authorLbl, gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        content.add(authorField, gbc);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(72, 61, 139));
        JButton saveBtn = new JButton("Add Book");
        JButton cancelBtn = new JButton("Cancel");
        styleDialogButton(saveBtn, new Color(50, 205, 50));
        styleDialogButton(cancelBtn, new Color(220, 20, 60));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            if (!title.isEmpty() && !author.isEmpty()) {
                library.addBook(new Book(title, author));
                renderBooks(library.getBooks());
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Both title and author are required.");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 250), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private void styleDialogButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.brighter());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

class WrapLayout extends FlowLayout {
    public WrapLayout() {
        super(FlowLayout.LEFT);
    }

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }

    public Dimension minimumLayoutSize(Container target) {
        return layoutSize(target, false);
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int hgap = getHgap();
            int vgap = getVgap();
            int w = target.getWidth();
            if (w == 0)
                w = Integer.MAX_VALUE;
            Insets insets = target.getInsets();
            int maxWidth = w - (insets.left + insets.right + hgap * 2);
            int x = 0, y = vgap;
            int rowHeight = 0;
            for (Component c : target.getComponents()) {
                if (!c.isVisible())
                    continue;
                Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                if (x == 0 || x + d.width <= maxWidth) {
                    x += d.width + hgap;
                    rowHeight = Math.max(rowHeight, d.height);
                } else {
                    x = d.width + hgap;
                    y += rowHeight + vgap;
                    rowHeight = d.height;
                }
            }
            y += rowHeight + vgap;
            return new Dimension(maxWidth, y + insets.top + insets.bottom);
        }
    }
}
