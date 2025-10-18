import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class PizzaGUIFrame extends JFrame {

    private JRadioButton thinCrust, regularCrust, deepDish;
    private JComboBox<String> sizeCombo;
    private JCheckBox[] toppings;
    private JTextArea receiptArea;
    private JButton orderButton, clearButton, quitButton;

    private final double TAX_RATE = 0.07;

    public PizzaGUIFrame() {
        setTitle("Pizza Order Form - Lab 06");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));


        JPanel crustPanel = createCrustPanel();
        JPanel sizePanel = createSizePanel();
        JPanel toppingsPanel = createToppingsPanel();
        JPanel receiptPanel = createReceiptPanel();
        JPanel buttonPanel = createButtonPanel();


        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        topPanel.add(crustPanel);
        topPanel.add(sizePanel);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(toppingsPanel, BorderLayout.CENTER);
        centerPanel.add(receiptPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createCrustPanel() {
        thinCrust = new JRadioButton("Thin");
        regularCrust = new JRadioButton("Regular");
        deepDish = new JRadioButton("Deep-dish");

        ButtonGroup crustGroup = new ButtonGroup();
        crustGroup.add(thinCrust);
        crustGroup.add(regularCrust);
        crustGroup.add(deepDish);

        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(new TitledBorder("Crust Type"));
        panel.add(thinCrust);
        panel.add(regularCrust);
        panel.add(deepDish);
        return panel;
    }

    private JPanel createSizePanel() {
        String[] sizes = {"Small ($8.00)", "Medium ($12.00)", "Large ($16.00)", "Super ($20.00)"};
        sizeCombo = new JComboBox<>(sizes);

        JPanel panel = new JPanel(new GridLayout(1, 1));
        panel.setBorder(new TitledBorder("Pizza Size"));
        panel.add(sizeCombo);
        return panel;
    }

    private JPanel createToppingsPanel() {
        String[] toppingNames = {
                "Pepperoni", "Mushrooms", "Bacon", "Onions", "Extra Cheese", "Pineapple"
        };

        toppings = new JCheckBox[toppingNames.length];
        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.setBorder(new TitledBorder("Toppings ($1.00 each)"));

        for (int i = 0; i < toppingNames.length; i++) {
            toppings[i] = new JCheckBox(toppingNames[i]);
            panel.add(toppings[i]);
        }
        return panel;
    }

    private JPanel createReceiptPanel() {
        receiptArea = new JTextArea(10, 40);
        receiptArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Order Receipt"));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        orderButton = new JButton("Order");
        clearButton = new JButton("Clear");
        quitButton = new JButton("Quit");

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panel.add(orderButton);
        panel.add(clearButton);
        panel.add(quitButton);

        // Button Actions
        orderButton.addActionListener(e -> processOrder());
        clearButton.addActionListener(e -> clearForm());
        quitButton.addActionListener(e -> confirmExit());

        return panel;
    }

    private void processOrder() {
        // Crust
        String crust = null;
        if (thinCrust.isSelected()) crust = "Thin Crust";
        else if (regularCrust.isSelected()) crust = "Regular Crust";
        else if (deepDish.isSelected()) crust = "Deep-dish Crust";

        if (crust == null) {
            JOptionPane.showMessageDialog(this, "Please select a crust type!");
            return;
        }

        // Size
        int sizeIndex = sizeCombo.getSelectedIndex();
        double basePrice = switch (sizeIndex) {
            case 0 -> 8.00;
            case 1 -> 12.00;
            case 2 -> 16.00;
            case 3 -> 20.00;
            default -> 0;
        };
        String size = (String) sizeCombo.getSelectedItem();

        // Toppings
        ArrayList<String> selectedToppings = new ArrayList<>();
        for (JCheckBox topping : toppings) {
            if (topping.isSelected()) selectedToppings.add(topping.getText());
        }

        if (selectedToppings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one topping!");
            return;
        }

        // Calculations
        double toppingCost = selectedToppings.size() * 1.00;
        double subTotal = basePrice + toppingCost;
        double tax = subTotal * TAX_RATE;
        double total = subTotal + tax;

        // Receipt
        StringBuilder receipt = new StringBuilder();
        receipt.append("=========================================\n");
        receipt.append(String.format("%-25s $%.2f%n", crust + " - " + size, basePrice));
        receipt.append("-----------------------------------------\n");

        for (String t : selectedToppings) {
            receipt.append(String.format("%-25s $1.00%n", t));
        }

        receipt.append("\n-----------------------------------------\n");
        receipt.append(String.format("%-25s $%.2f%n", "Sub-total:", subTotal));
        receipt.append(String.format("%-25s $%.2f%n", "Tax (7%):", tax));
        receipt.append("-----------------------------------------\n");
        receipt.append(String.format("%-25s $%.2f%n", "TOTAL:", total));
        receipt.append("=========================================\n");

        receiptArea.setText(receipt.toString());
    }

    private void clearForm() {
        thinCrust.setSelected(false);
        regularCrust.setSelected(false);
        deepDish.setSelected(false);
        sizeCombo.setSelectedIndex(0);
        for (JCheckBox topping : toppings) topping.setSelected(false);
        receiptArea.setText("");
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to quit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
