import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;

// Parent class 
class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private double price;

    public MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "Name: " + name + " Price: " + price + " $";
    }
}

// Child class 1
class Beverage extends MenuItem {
    private static final long serialVersionUID = 1L;
    private boolean isHot;

    public Beverage(String name, double price, boolean isHot) {
        super(name, price);
        this.isHot = isHot;
    }

    public boolean isHot() {
        return isHot;
    }

    @Override
    public String toString() {
        return super.toString() + " Hot: " + (isHot ? "Yes" : "No");
    }
}

// Child class 2
class Food extends MenuItem {
    private static final long serialVersionUID = 1L;
    private boolean isVegan;

    public Food(String name, double price, boolean isVegan) {
        super(name, price);
        this.isVegan = isVegan;
    }

    public boolean isVegan() {
        return isVegan;
    }

    @Override
    public String toString() {
        return super.toString() + " Vegan: " + (isVegan ? "Yes" : "No");
    }
}

// Group class
class Menu implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<MenuItem> items;

    public Menu() {
        items = new ArrayList<>();
    }

    public void addItem(MenuItem item) {
        items.add(item);
    }

    public MenuItem findItemByName(String name) {
        for (MenuItem item : items) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    public List<MenuItem> findItemsByName(String partialName) {
        List<MenuItem> matches = new ArrayList<>();
        String searchText = partialName.trim().toLowerCase();

        for (MenuItem item : items) {
            if (item.getName().toLowerCase().contains(searchText)) {
                matches.add(item);
            }
        }
        return matches;
    }

    public List<MenuItem> getAllItems() {
        return items;
    }

    public void clearItems() {
        items.clear();
    }
}
// Custom layout class for wrapping components
class WrapLayout extends FlowLayout {

    public WrapLayout() {
        super();
    }

    public WrapLayout(int align) {
        super(align);
    }

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension minimum = layoutSize(target, false);
        minimum.width -= (getHgap() + 1);
        return minimum;
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int targetWidth;

            Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
            if (scrollPane != null) {
                targetWidth = ((JScrollPane) scrollPane).getViewport().getWidth();
            } else {
                targetWidth = target.getWidth();
            }

            if (targetWidth == 0) {
                targetWidth = Integer.MAX_VALUE;
            }

            Insets insets = target.getInsets();
            int maxWidth = targetWidth - (insets.left + insets.right + getHgap() * 2);

            Dimension dim = new Dimension(0, 0);
            int rowWidth = 0;
            int rowHeight = 0;

            int nmembers = target.getComponentCount();

            for (int i = 0; i < nmembers; i++) {
                Component m = target.getComponent(i);
                if (m.isVisible()) {
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if ((rowWidth + d.width) > maxWidth) {
                        addRow(dim, rowWidth, rowHeight);
                        rowWidth = 0;
                        rowHeight = 0;
                    }

                    if (rowWidth != 0) {
                        rowWidth += getHgap();
                    }
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
            }
            addRow(dim, rowWidth, rowHeight);

            dim.width += insets.left + insets.right + getHgap() * 2;
            dim.height += insets.top + insets.bottom + getVgap() * 2;

            return dim;
        }
    }

    private void addRow(Dimension dim, int rowWidth, int rowHeight) {
        dim.width = Math.max(dim.width, rowWidth);
        if (dim.height > 0) {
            dim.height += getVgap();
        }
        dim.height += rowHeight;
    }
}

// Main class with Swing GUI
public class CafeManagementSystem {
    private static Menu menu = new Menu();
    private static JPanel centerPanel, specialPanel;
    private static JTextField searchField;
    private static JTextField nameField, priceField;
    private static JButton foodButton, drinksButton, yesButton, noButton;
    private static JLabel specialLabel;
    private static JComboBox<String> typeFilter;
    private static JComboBox<String> detailFilter;
    private static JSlider priceFilter;
    private static JLabel priceFilterLabel;
    private static boolean updatingFilterOptions = false;
    private static boolean isAddingFood = false;
    private static Boolean isSpecialOptionSelected = null;
    private static JFrame mainFrame;
    private static JDialog optionsDialog;
    private static final File DATA_DIRECTORY = new File(
            System.getProperty("user.home"), ".cafe-management-system");
    private static final File MENU_DATA_FILE = new File(DATA_DIRECTORY, "menu.dat");
    private static final File SETTINGS_FILE = new File(DATA_DIRECTORY, "settings.properties");
    private static int initialWidth = 850;
    private static int initialHeight = 700;

    public static void main(String[] args) {
        loadMenu();
        loadWindowSize();
        SwingUtilities.invokeLater(CafeManagementSystem::createAndShowGUI);
    }

    private static void loadMenu() {
        if (!MENU_DATA_FILE.isFile()) {
            return;
        }

        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(MENU_DATA_FILE))) {
            Object loaded = input.readObject();
            if (loaded instanceof Menu) {
                menu = (Menu) loaded;
            }
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Saved menu data could not be loaded. Starting with an empty menu.");
        }
    }

    private static void saveMenu() {
        try {
            if (!DATA_DIRECTORY.exists() && !DATA_DIRECTORY.mkdirs()) {
                throw new IOException("Could not create data directory.");
            }
            try (ObjectOutputStream output =
                         new ObjectOutputStream(new FileOutputStream(MENU_DATA_FILE))) {
                output.writeObject(menu);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not save menu data: " + e.getMessage());
        }
    }

    private static void loadWindowSize() {
        java.util.Properties settings = new java.util.Properties();
        if (!SETTINGS_FILE.isFile()) {
            return;
        }

        try (FileInputStream input = new FileInputStream(SETTINGS_FILE)) {
            settings.load(input);
            initialWidth = Integer.parseInt(settings.getProperty("width", "850"));
            initialHeight = Integer.parseInt(settings.getProperty("height", "700"));
        } catch (IOException | NumberFormatException ignored) {
            initialWidth = 850;
            initialHeight = 700;
        }
    }

    private static void saveWindowSize(int width, int height) {
        java.util.Properties settings = new java.util.Properties();
        settings.setProperty("width", Integer.toString(width));
        settings.setProperty("height", Integer.toString(height));

        try {
            if (!DATA_DIRECTORY.exists() && !DATA_DIRECTORY.mkdirs()) {
                throw new IOException("Could not create data directory.");
            }
            try (FileOutputStream output = new FileOutputStream(SETTINGS_FILE)) {
                settings.store(output, "Cafe Management System settings");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not save window settings: " + e.getMessage());
        }
    }

    private static void setPlaceholder(JTextField field, String placeholder) {
        field.setForeground(Color.GRAY);
        field.setText(placeholder);

        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setForeground(Color.GRAY);
                    field.setText(placeholder);
                }
            }
        });
    }

    private static JPanel createItemCard(MenuItem item) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(180, 225));
        card.setBackground(new Color(0x3E2723));
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel for centered image and name
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JLabel imageLabel;
        try {
            String imagePath = (item instanceof Food) ? "./biryani.png" : "./Beverage.png";
            ImageIcon icon = new ImageIcon(imagePath);
            imageLabel = new JLabel(icon);
        } catch (Exception e) {
            imageLabel = new JLabel("No Image");
        }
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Quicksand Light", Font.BOLD, 18));
        nameLabel.setForeground(new Color(255, 152, 0));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setVerticalTextPosition(JLabel.BOTTOM);
        nameLabel.setHorizontalTextPosition(JLabel.CENTER);

        centerPanel.add(imageLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(nameLabel);

        // Panel for left-aligned price and tag
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel priceLabel = new JLabel("Price: $" + item.getPrice());
        priceLabel.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        priceLabel.setForeground(new Color(255, 152, 0));

        JLabel tagLabel = new JLabel();
        tagLabel.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        tagLabel.setForeground(new Color(255, 152, 0));

        if (item instanceof Food) {
            tagLabel.setText(((Food) item).isVegan() ? "Vegan" : "Non-Vegan");
        } else if (item instanceof Beverage) {
            tagLabel.setText(((Beverage) item).isHot() ? "Hot Drink" : "Cold Drink");
        }

        bottomPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        bottomPanel.add(priceLabel);
        bottomPanel.add(tagLabel);

        // Add both panels
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        return card;
    }

    private static JPanel wrapWithPadding(JComponent component, int top, int left, int bottom, int right) {
        JPanel paddedPanel = new JPanel(new BorderLayout());
        paddedPanel.setOpaque(false); // preserve parent background
        paddedPanel.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        paddedPanel.add(component, BorderLayout.CENTER);
        return paddedPanel;
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Café Management System");
        mainFrame = frame;
        frame.setIconImage(new ImageIcon("./coffee-cup.png").getImage());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(true);
        frame.setSize(initialWidth, initialHeight);
        frame.setLocation(500, 200);
        frame.getContentPane().setBackground(new Color(0x1b1b1b));
        frame.setMinimumSize(new Dimension(650, 600));
        frame.setLayout(new BorderLayout());
        Color borderColor = new Color(0x1b1b1b);
        int borderThickness = 5;
        Border coloredBorder = BorderFactory.createLineBorder(borderColor, borderThickness);
        frame.getRootPane().setBorder(coloredBorder);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveMenu();
                saveWindowSize(frame.getWidth(), frame.getHeight());
            }
        });

        frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "openOptions");
        frame.getRootPane().getActionMap().put("openOptions", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showOptionsDialog();
            }
        });

        // Name Label
        JLabel nameLabel = new JLabel("Name");
        nameLabel.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        nameLabel.setForeground(new Color(0xFFFFFF));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));

        // Top Panel
        JPanel panelTop = new JPanel();
        panelTop.setBackground(new Color(0x3E2723));
        panelTop.setPreferredSize(new Dimension(0, 128));
        panelTop.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(panelTop, BorderLayout.NORTH);
        Border marginbetween = BorderFactory.createMatteBorder(0, 0, 18, 0, new Color(0x1b1b1b));
        panelTop.setBorder(BorderFactory.createCompoundBorder(
                marginbetween,
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel labelTop = new JLabel("Cafe Management System");
        ImageIcon labelTopIcon = new ImageIcon("./coffee-cup.png");
        labelTop.setIcon(labelTopIcon);
        labelTop.setFont(new Font("Quicksand Light", Font.BOLD, 36));
        labelTop.setForeground(new Color(255, 152, 0));
        labelTop.setVerticalAlignment(JLabel.CENTER);
        labelTop.setHorizontalAlignment(JLabel.CENTER);
        labelTop.setHorizontalTextPosition(JLabel.TRAILING);
        labelTop.setVerticalTextPosition(JLabel.CENTER);
        panelTop.add(labelTop);

        // Left Panel - Search (Using GridBagLayout)
        JPanel panelLeft = new JPanel(new GridBagLayout());
        panelLeft.setBackground(new Color(0x3E2723));
        panelLeft.setPreferredSize(new Dimension(200, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0); // No spacing around components
        gbc.anchor = GridBagConstraints.NORTH; // Align everything to the top

        // Label at top
        JLabel labelLeft = new JLabel("Find Item");
        ImageIcon labelLeftIcon = new ImageIcon("./coffee.png");
        labelLeft.setIcon(labelLeftIcon);
        labelLeft.setFont(new Font("Quicksand Light", Font.BOLD, 18));
        labelLeft.setForeground(new Color(255, 152, 0));
        labelLeft.setBackground(new Color(121, 85, 72));
        labelLeft.setOpaque(true);
        labelLeft.setVerticalAlignment(JLabel.CENTER);
        labelLeft.setHorizontalAlignment(JLabel.CENTER);
        labelLeft.setHorizontalTextPosition(JLabel.TRAILING);
        labelLeft.setVerticalTextPosition(JLabel.CENTER);
        labelLeft.setPreferredSize(new Dimension(200, 60));
        labelLeft.setMinimumSize(new Dimension(200, 60));
        labelLeft.setMaximumSize(new Dimension(200, 60));

        gbc.gridy = 0;
        gbc.weighty = 0; // Don’t expand vertically
        panelLeft.add(labelLeft, gbc);

        // Name label
        gbc.gridy = 1;
        panelLeft.add(nameLabel, gbc);

        // Search field
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(160, 30));
        searchField.setMaximumSize(new Dimension(180, 30));
        searchField.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        searchField.setForeground(Color.BLACK);
        searchField.setBackground(new Color(0x5D4037));
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        searchField.addActionListener(e -> searchItem());
        setPlaceholder(searchField, "Write the item name here...");

        // Confirm button
        JButton showAllButton = new JButton("Show All Items");
        showAllButton.addActionListener(e -> {
            setPlaceholder(searchField, "Write the item name here...");
            typeFilter.setSelectedIndex(0);
            detailFilter.setSelectedIndex(0);
            priceFilter.setValue(priceFilter.getMaximum());
            updateFilterOptions();
            searchItem();
        });
        showAllButton.setPreferredSize(new Dimension(160, 30));
        showAllButton.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        showAllButton.setForeground(Color.BLACK);
        showAllButton.setBackground(new Color(255, 152, 0));
        showAllButton.setFocusable(false);
        showAllButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        gbc.gridy = 2;

        // Wrapper panel for left margin
        JPanel searchWrapper = new JPanel(new BorderLayout());
        searchWrapper.setBackground(new Color(0x3E2723));
        searchWrapper.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5)); // Left margin only
        searchWrapper.add(searchField, BorderLayout.CENTER);

        // Add to GridBagLayout
        gbc.gridy = 3;
        gbc.weighty = 0;
        panelLeft.add(searchWrapper, gbc);

        JPanel buttonWrapper = new JPanel(new BorderLayout());
        buttonWrapper.setBackground(new Color(0x3E2723)); // Match parent background
        buttonWrapper.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5)); // Top, Left, Bottom, Right
        buttonWrapper.add(showAllButton, BorderLayout.CENTER);

        gbc.gridy = 4;
        panelLeft.add(buttonWrapper, gbc);

        JLabel typeFilterLabel = new JLabel("Item Type");
        typeFilterLabel.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        typeFilterLabel.setForeground(Color.WHITE);
        gbc.gridy = 5;
        panelLeft.add(wrapWithPadding(typeFilterLabel, 5, 5, 0, 5), gbc);

        typeFilter = new JComboBox<>(new String[]{"All Items", "Food", "Drinks"});
        typeFilter.setMaximumSize(new Dimension(180, 30));
        typeFilter.setFont(new Font("Quicksand Light", Font.BOLD, 13));
        typeFilter.addActionListener(e -> {
            updateFilterOptions();
            searchItem();
        });
        gbc.gridy = 6;
        panelLeft.add(wrapWithPadding(typeFilter, 0, 5, 0, 5), gbc);

        JLabel detailFilterLabel = new JLabel("Details");
        detailFilterLabel.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        detailFilterLabel.setForeground(Color.WHITE);
        gbc.gridy = 7;
        panelLeft.add(wrapWithPadding(detailFilterLabel, 5, 5, 0, 5), gbc);

        detailFilter = new JComboBox<>(new String[]{
                "All Details", "Vegan", "Non-Vegan", "Hot Drinks", "Cold Drinks"
        });
        detailFilter.setMaximumSize(new Dimension(180, 30));
        detailFilter.setFont(new Font("Quicksand Light", Font.BOLD, 13));
        detailFilter.addActionListener(e -> {
            updateFilterOptions();
            searchItem();
        });
        gbc.gridy = 8;
        panelLeft.add(wrapWithPadding(detailFilter, 0, 5, 0, 5), gbc);

        priceFilterLabel = new JLabel("Maximum Price: $0");
        priceFilterLabel.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        priceFilterLabel.setForeground(Color.WHITE);
        gbc.gridy = 9;
        panelLeft.add(wrapWithPadding(priceFilterLabel, 5, 5, 0, 5), gbc);

        priceFilter = new JSlider(0, 5000, 5000);
        priceFilter.setMajorTickSpacing(500);
        priceFilter.setPaintTicks(true);
        priceFilter.setBackground(new Color(0x3E2723));
        priceFilter.setForeground(new Color(255, 152, 0));
        priceFilter.setMaximumSize(new Dimension(180, 40));
        priceFilter.setValue(priceFilter.getMaximum());
        priceFilter.addChangeListener(e -> {
            priceFilterLabel.setText("Maximum Price: $" + priceFilter.getValue());
            if (!priceFilter.getValueIsAdjusting()) {
                searchItem();
            }
        });
        gbc.gridy = 10;
        panelLeft.add(wrapWithPadding(priceFilter, 0, 5, 0, 5), gbc);

        // Glue/filler to push everything to top
        gbc.gridy = 11;
        gbc.weighty = 1;
        panelLeft.add(Box.createVerticalGlue(), gbc);

        // Add to frame
        frame.add(panelLeft, BorderLayout.WEST);

        // Center Panel - Display Results
        centerPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 15, 15));
        centerPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(centerPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Right Panel - Add Item (Using GridBagLayout)
        JPanel panelRight = new JPanel(new GridBagLayout());
        panelRight.setBackground(new Color(0x3E2723));
        panelRight.setPreferredSize(new Dimension(200, 0));

        GridBagConstraints gbcRight = new GridBagConstraints();
        gbcRight.fill = GridBagConstraints.HORIZONTAL;
        gbcRight.gridx = 0;
        gbcRight.weightx = 1.0;
        gbcRight.insets = new Insets(0, 0, 10, 0); // Spacing between components
        gbcRight.anchor = GridBagConstraints.NORTH; // Align everything to the top

        // Label at top
        JLabel labelRight = new JLabel("Add Item");
        ImageIcon labelRightIcon = new ImageIcon("./fast-food.png");
        labelRight.setIcon(labelRightIcon);
        labelRight.setFont(new Font("Quicksand Light", Font.BOLD, 18));
        labelRight.setForeground(new Color(255, 152, 0));
        labelRight.setBackground(new Color(121, 85, 72));
        labelRight.setOpaque(true);
        labelRight.setVerticalAlignment(JLabel.CENTER);
        labelRight.setHorizontalAlignment(JLabel.CENTER);
        labelRight.setHorizontalTextPosition(JLabel.TRAILING);
        labelRight.setVerticalTextPosition(JLabel.CENTER);
        labelRight.setPreferredSize(new Dimension(200, 60));
        labelRight.setMinimumSize(new Dimension(200, 60));
        labelRight.setMaximumSize(new Dimension(200, 60));

        gbcRight.gridy = 0;
        gbcRight.weighty = 0; // Don’t expand vertically
        panelRight.add(labelRight, gbcRight);

        // Name label
        JLabel nameLabelRight = new JLabel("Item Name");
        nameLabelRight.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        nameLabelRight.setForeground(new Color(0xFFFFFF));
        gbcRight.gridy = 1;
        panelRight.add(wrapWithPadding(nameLabelRight, 5, 5, 0, 5), gbcRight);

        // Name field
        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(160, 30));
        nameField.setMaximumSize(new Dimension(180, 30));
        nameField.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        nameField.setForeground(Color.BLACK);
        nameField.setBackground(new Color(0x5D4037));
        nameField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        setPlaceholder(nameField, "Write the item name here...");
        gbcRight.gridy = 2;
        panelRight.add(wrapWithPadding(nameField, 5, 5, 0, 5), gbcRight);

        // Price label
        JLabel priceLabelRight = new JLabel("Price");
        priceLabelRight.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        priceLabelRight.setForeground(new Color(0xFFFFFF));
        ;
        gbcRight.gridy = 3;
        panelRight.add(wrapWithPadding(priceLabelRight, 5, 5, 0, 5), gbcRight);

        // Price field
        priceField = new JTextField();
        priceField.setPreferredSize(new Dimension(160, 30));
        priceField.setMaximumSize(new Dimension(180, 30));
        priceField.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        priceField.setForeground(Color.BLACK);
        priceField.setBackground(new Color(0x5D4037));
        priceField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        setPlaceholder(priceField, "Enter the price here...");
        gbcRight.gridy = 4;
        panelRight.add(wrapWithPadding(priceField, 5, 5, 0, 5), gbcRight);

        // Type label
        JLabel typeLabel = new JLabel("Food / Drinks");
        typeLabel.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        typeLabel.setForeground(new Color(0xFFFFFF));
        gbcRight.gridy = 5;
        panelRight.add(wrapWithPadding(typeLabel, 5, 5, 0, 5), gbcRight);

        // Food and Drinks buttons
        JPanel typePanel = new JPanel(new GridLayout(1, 2, 5, 0));
        typePanel.setBackground(new Color(0x3E2723));
        foodButton = new JButton("Food");
        drinksButton = new JButton("Drinks");
        foodButton.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        drinksButton.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        foodButton.setForeground(Color.BLACK);
        drinksButton.setForeground(Color.BLACK);
        foodButton.setBackground(new Color(255, 152, 0));
        drinksButton.setBackground(new Color(255, 152, 0));
        foodButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        drinksButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        foodButton.setFocusable(false);
        drinksButton.setFocusable(false);
        typePanel.add(foodButton);
        typePanel.add(drinksButton);
        gbcRight.gridy = 6;
        panelRight.add(wrapWithPadding(typePanel, 5, 5, 0, 5), gbcRight);

        // Special label
        specialLabel = new JLabel();
        specialLabel.setFont(new Font("Quicksand Light", Font.PLAIN, 14));
        specialLabel.setForeground(new Color(0xFFFFFF));
        specialLabel.setVisible(false);
        gbcRight.gridy = 7;
        panelRight.add(wrapWithPadding(specialLabel, 5, 5, 0, 5), gbcRight);

        // Yes and No buttons
        specialPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        specialPanel.setBackground(new Color(0x3E2723));
        yesButton = new JButton("Yes");
        noButton = new JButton("No");
        yesButton.setEnabled(false);
        noButton.setEnabled(false);
        yesButton.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        noButton.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        yesButton.setForeground(Color.BLACK);
        noButton.setForeground(Color.BLACK);
        yesButton.setFocusable(false);
        noButton.setFocusable(false);
        yesButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        noButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        specialPanel.add(yesButton);
        specialPanel.add(noButton);
        specialPanel.setVisible(false);
        gbcRight.gridy = 8;
        panelRight.add(wrapWithPadding(specialPanel, 5, 5, 0, 5), gbcRight);

        // Confirm button
        JButton confirmButton = new JButton("Confirm");
        confirmButton.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        confirmButton.setForeground(Color.BLACK);
        confirmButton.setBackground(new Color(255, 152, 0));
        confirmButton.setFocusable(false);
        confirmButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        gbcRight.gridy = 9;
        panelRight.add(wrapWithPadding(confirmButton, 5, 5, 0, 5), gbcRight);

        // Glue/filler to push everything to top
        gbcRight.gridy = 10;
        gbcRight.weighty = 1; // Take remaining vertical space
        panelRight.add(Box.createVerticalGlue(), gbcRight);

        // Add to frame
        frame.add(panelRight, BorderLayout.EAST);

        // Button Actions
        foodButton.addActionListener(e -> {
            isAddingFood = true;
            specialLabel.setText("Vegan?");
            isSpecialOptionSelected = null;
            yesButton.setEnabled(true);
            noButton.setEnabled(true);
            resetSpecialButtonStyles();

            specialLabel.setVisible(true);
            specialPanel.setVisible(true);
            panelRight.revalidate();
            panelRight.repaint();
        });

        drinksButton.addActionListener(e -> {
            isAddingFood = false;
            specialLabel.setText("Hot?");
            isSpecialOptionSelected = null;
            yesButton.setEnabled(true);
            noButton.setEnabled(true);
            resetSpecialButtonStyles();

            specialLabel.setVisible(true);
            specialPanel.setVisible(true);
            panelRight.revalidate();
            panelRight.repaint();
        });

        yesButton.addActionListener(e -> {
            isSpecialOptionSelected = true;
            highlightSelectedButton(yesButton, noButton);
        });

        noButton.addActionListener(e -> {
            isSpecialOptionSelected = false;
            highlightSelectedButton(noButton, yesButton);
        });

        confirmButton.addActionListener(e -> addItem());

        centerPanel.removeAll();
        for (MenuItem item : menu.getAllItems()) {
            centerPanel.add(createItemCard(item));
        }
        centerPanel.revalidate();
        centerPanel.repaint();

        updateFilterOptions();

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchItem();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchItem();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchItem();
            }
        });

        frame.setVisible(true);
    }

    private static void showOptionsDialog() {
        if (optionsDialog != null && optionsDialog.isVisible()) {
            optionsDialog.dispose();
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "Options", true);
        optionsDialog = dialog;
        dialog.setSize(360, 220);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(0x1b1b1b));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(0x1b1b1b));
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel resolutionLabel = new JLabel("Window Resolution");
        resolutionLabel.setForeground(Color.WHITE);
        resolutionLabel.setFont(new Font("Quicksand Light", Font.BOLD, 14));
        resolutionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] resolutions = {
                "650 x 600",
                "850 x 700",
                "1024 x 768",
                "1280 x 720"
        };
        JComboBox<String> resolutionBox = new JComboBox<>(resolutions);
        resolutionBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        resolutionBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        int currentWidth = mainFrame.getWidth();
        int currentHeight = mainFrame.getHeight();
        String currentResolution = currentWidth + " x " + currentHeight;
        resolutionBox.setSelectedItem(currentResolution);

        resolutionBox.addActionListener(e -> {
            String selected = (String) resolutionBox.getSelectedItem();
            if (selected == null) {
                return;
            }
            String[] size = selected.split(" x ");
            if (size.length == 2) {
                int width = Integer.parseInt(size[0].trim());
                int height = Integer.parseInt(size[1].trim());
                mainFrame.setSize(width, height);
                mainFrame.setLocationRelativeTo(null);
                saveWindowSize(width, height);
            }
        });

        JButton resetButton = new JButton("Reset All Menu Data");
        resetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetButton.setBackground(new Color(0xD10000));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusable(false);
        resetButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    dialog,
                    "Delete every added menu item?",
                    "Reset Menu Data",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                menu.clearItems();
                saveMenu();
                updatePriceFilterRange();
                searchItem();
                JOptionPane.showMessageDialog(dialog, "All menu data has been reset.");
            }
        });

        JButton closeButton = new JButton("Close");
        closeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        closeButton.setFocusable(false);
        closeButton.addActionListener(e -> dialog.dispose());

        content.add(resolutionLabel);
        content.add(Box.createRigidArea(new Dimension(0, 8)));
        content.add(resolutionBox);
        content.add(Box.createRigidArea(new Dimension(0, 18)));
        content.add(resetButton);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(closeButton);
        dialog.add(content, BorderLayout.CENTER);

        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeOptions");
        dialog.getRootPane().getActionMap().put("closeOptions", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.setVisible(true);
    }

    private static void resetSpecialButtonStyles() {
        if (isAddingFood) {
            // Food (Vegan?): Green (Yes) and Red (No)
            yesButton.setBackground(new Color(0x00A86B));
            noButton.setBackground(new Color(0xD10000));
        } else {
            // Drink (Hot?): Red (Yes) and Sky Blue (No)
            yesButton.setBackground(new Color(0xD10000));
            noButton.setBackground(new Color(0x87CEEB));
        }
    }

    private static Color adjustBrightness(Color color, float factor) {
        int r = Math.min(255, Math.max(0, (int) (color.getRed() * factor)));
        int g = Math.min(255, Math.max(0, (int) (color.getGreen() * factor)));
        int b = Math.min(255, Math.max(0, (int) (color.getBlue() * factor)));
        return new Color(r, g, b);
    }

    private static void highlightSelectedButton(JButton selected, JButton other) {
        Color originalSelectedColor;
        Color originalOtherColor;

        if (isAddingFood) {
            // Food: Green (yes), Red (no)
            if (selected == yesButton) {
                originalSelectedColor = new Color(0x00A86B);
                originalOtherColor = new Color(0xD10000);
            } else {
                originalSelectedColor = new Color(0xD10000);
                originalOtherColor = new Color(0x00A86B);
            }
        } else {
            // Drinks: Sky Blue (no), Red (yes)
            if (selected == noButton) {
                originalSelectedColor = new Color(0x87CEEB);
                originalOtherColor = new Color(0xD10000);
            } else {
                originalSelectedColor = new Color(0xD10000);
                originalOtherColor = new Color(0x87CEEB);
            }
        }

        // Highlight selected and dull the other
        selected.setBackground(adjustBrightness(originalSelectedColor, 1.2f));
        other.setBackground(adjustBrightness(originalOtherColor, 0.7f));
    }

    private static int getMaximumMenuPrice() {
        return 5000;
    }

    private static void updatePriceFilterRange() {
        if (priceFilter == null) {
            return;
        }

        int maximum = getMaximumMenuPrice();
        priceFilter.setMaximum(maximum);
        priceFilter.setValue(maximum);
        priceFilterLabel.setText("Maximum Price: $" + priceFilter.getValue());
    }

    private static void setComboBoxOptions(JComboBox<String> combo, String[] options) {
        combo.setModel(new DefaultComboBoxModel<>(options));
    }

    private static boolean containsComboOption(JComboBox<String> combo, String option) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (option.equals(combo.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static void updateFilterOptions() {
        if (typeFilter == null || detailFilter == null || updatingFilterOptions) {
            return;
        }

        updatingFilterOptions = true;
        try {
            String selectedType = (String) typeFilter.getSelectedItem();
            String selectedDetail = (String) detailFilter.getSelectedItem();

            if (selectedDetail == null) {
                selectedDetail = "All Details";
            }
            if (selectedType == null) {
                selectedType = "All Items";
            }

            if ("Vegan".equals(selectedDetail) || "Non-Vegan".equals(selectedDetail)) {
                setComboBoxOptions(typeFilter, new String[]{"All Items", "Food"});
                if (!"All Items".equals(selectedType)
                        && !"Food".equals(selectedType)) {
                    typeFilter.setSelectedItem("All Items");
                } else {
                    typeFilter.setSelectedItem(selectedType);
                }
            } else if ("Hot Drinks".equals(selectedDetail)
                    || "Cold Drinks".equals(selectedDetail)) {
                setComboBoxOptions(typeFilter, new String[]{"All Items", "Drinks"});
                if (!"All Items".equals(selectedType)
                        && !"Drinks".equals(selectedType)) {
                    typeFilter.setSelectedItem("All Items");
                } else {
                    typeFilter.setSelectedItem(selectedType);
                }
            } else {
                setComboBoxOptions(typeFilter,
                        new String[]{"All Items", "Food", "Drinks"});
                typeFilter.setSelectedItem(selectedType);
            }

            selectedType = (String) typeFilter.getSelectedItem();
            selectedDetail = (String) detailFilter.getSelectedItem();
            if (selectedDetail == null) {
                selectedDetail = "All Details";
            }

            if ("Food".equals(selectedType)) {
                setComboBoxOptions(detailFilter,
                        new String[]{"All Details", "Vegan", "Non-Vegan"});
                if (!containsComboOption(detailFilter, selectedDetail)) {
                    detailFilter.setSelectedItem("All Details");
                } else {
                    detailFilter.setSelectedItem(selectedDetail);
                }
            } else if ("Drinks".equals(selectedType)) {
                setComboBoxOptions(detailFilter,
                        new String[]{"All Details", "Hot Drinks", "Cold Drinks"});
                if (!containsComboOption(detailFilter, selectedDetail)) {
                    detailFilter.setSelectedItem("All Details");
                } else {
                    detailFilter.setSelectedItem(selectedDetail);
                }
            } else {
                setComboBoxOptions(detailFilter,
                        new String[]{
                                "All Details", "Vegan", "Non-Vegan",
                                "Hot Drinks", "Cold Drinks"
                        });
                detailFilter.setSelectedItem(selectedDetail);
            }
        } finally {
            updatingFilterOptions = false;
        }
    }

    private static void searchItem() {
        if (searchField == null || centerPanel == null) {
            return;
        }

        String name = searchField.getText().trim();
        String selectedType = typeFilter == null
                ? "All Items" : (String) typeFilter.getSelectedItem();
        String selectedDetail = detailFilter == null
                ? "All Details" : (String) detailFilter.getSelectedItem();
        int maximumPrice = priceFilter == null
                ? Integer.MAX_VALUE : priceFilter.getValue();

        centerPanel.removeAll();

        boolean hasNameFilter =
                !name.isEmpty() && !name.equals("Write the item name here...");
        List<MenuItem> matches = new ArrayList<>();

        for (MenuItem item : menu.getAllItems()) {
            if (hasNameFilter
                    && !item.getName().toLowerCase().contains(name.toLowerCase())) {
                continue;
            }
            if ("Food".equals(selectedType) && !(item instanceof Food)) {
                continue;
            }
            if ("Drinks".equals(selectedType) && !(item instanceof Beverage)) {
                continue;
            }
            if ("Vegan".equals(selectedDetail)
                    && (!(item instanceof Food) || !((Food) item).isVegan())) {
                continue;
            }
            if ("Non-Vegan".equals(selectedDetail)
                    && (!(item instanceof Food) || ((Food) item).isVegan())) {
                continue;
            }
            if ("Hot Drinks".equals(selectedDetail)
                    && (!(item instanceof Beverage) || !((Beverage) item).isHot())) {
                continue;
            }
            if ("Cold Drinks".equals(selectedDetail)
                    && (!(item instanceof Beverage) || ((Beverage) item).isHot())) {
                continue;
            }
            if (item.getPrice() > maximumPrice) {
                continue;
            }
            matches.add(item);
        }

        if (!matches.isEmpty()) {
            for (MenuItem item : matches) {
                centerPanel.add(createItemCard(item));
            }
        } else {
            JLabel notFoundLabel = new JLabel("No items match the filters.", JLabel.CENTER);
            notFoundLabel.setForeground(Color.RED);
            centerPanel.add(notFoundLabel);
        }

        centerPanel.revalidate();
        centerPanel.repaint();
    }

    private static void addItem() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || name.equals("Write the item name here...")
                || priceText.equals("Enter the price here...")) {
            JOptionPane.showMessageDialog(null, "Please enter a valid name and price.");
            return;
        }

        if (isSpecialOptionSelected == null) {
            JOptionPane.showMessageDialog(null, "Please select Yes or No for Vegan/Hot.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid price format.");
            return;
        }

        MenuItem newItem;
        if (isAddingFood) {
            newItem = new Food(name, price, isSpecialOptionSelected);
        } else {
            newItem = new Beverage(name, price, isSpecialOptionSelected);
        }

        menu.addItem(newItem);
        saveMenu();
        updatePriceFilterRange();
        searchItem();

        JOptionPane.showMessageDialog(null, "Item added successfully!");
        nameField.setText("");
        priceField.setText("");
        isSpecialOptionSelected = null;
        resetSpecialButtonStyles();
        specialLabel.setVisible(false);
        specialPanel.setVisible(false);
        yesButton.setEnabled(false);
        noButton.setEnabled(false);
    }
}
