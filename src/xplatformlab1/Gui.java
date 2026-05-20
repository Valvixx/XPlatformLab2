package xplatformlab1;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.AbstractTableModel;

public class Gui extends JFrame {

    private final ArrayList<RecIntegral> integralRecords = new ArrayList<>();
    private final ArrayList<RecIntegral> tableRecords = new ArrayList<>();
    private final IntegralTableModel tableModel = new IntegralTableModel(tableRecords);

    private JTextField lowerLimitField;
    private JTextField upperLimitField;
    private JTextField stepField;
    private JTable integralTable;
    private JButton addButton;
    private JButton deleteButton;
    private JButton calculateButton;
    private JButton clearButton;
    private JButton fillButton;

    public Gui() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Лабораторные работы 1-2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        lowerLimitField = new JTextField(8);
        upperLimitField = new JTextField(8);
        stepField = new JTextField(8);

        addButton = new JButton("Добавить");
        deleteButton = new JButton("Удалить");
        calculateButton = new JButton("Вычислить");
        clearButton = new JButton("Очистить");
        fillButton = new JButton("Заполнить");

        integralTable = new JTable(tableModel);
        integralTable.setRowHeight(24);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Нижний предел"));
        inputPanel.add(lowerLimitField);
        inputPanel.add(new JLabel("Верхний предел"));
        inputPanel.add(upperLimitField);
        inputPanel.add(new JLabel("Шаг"));
        inputPanel.add(stepField);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.add(addButton);
        actionPanel.add(deleteButton);
        actionPanel.add(calculateButton);
        actionPanel.add(clearButton);
        actionPanel.add(fillButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(actionPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(integralTable), BorderLayout.CENTER);

        bindActions();

        setSize(900, 500);
        setLocationRelativeTo(null);
    }

    private void bindActions() {
        addButton.addActionListener(evt -> addRecord());
        deleteButton.addActionListener(evt -> deleteSelectedRecord());
        calculateButton.addActionListener(evt -> calculateSelectedRecord());
        clearButton.addActionListener(evt -> clearRecords());
        fillButton.addActionListener(evt -> fillRecords());
    }

    private void addRecord() {
        try {
            RecIntegral record = RecIntegral.fromStrings(
                lowerLimitField.getText(),
                upperLimitField.getText(),
                stepField.getText()
            );
            integralRecords.add(record);
            tableRecords.add(record);
            tableModel.fireTableRowsInserted(tableRecords.size() - 1, tableRecords.size() - 1);
            lowerLimitField.setText("");
            upperLimitField.setText("");
            stepField.setText("");
        } catch (InvalidIntegralDataException ex) {
            showValidationError(ex);
        }
    }

    private void deleteSelectedRecord() {
        int selectedRow = integralTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Выберите строку для удаления.", "Предупреждение",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        RecIntegral record = tableRecords.remove(selectedRow);
        integralRecords.remove(record);
        tableModel.fireTableRowsDeleted(selectedRow, selectedRow);
    }

    private void clearRecords() {
        tableRecords.clear();
        tableModel.fireTableDataChanged();
    }

    private void fillRecords() {
        tableRecords.clear();
        tableRecords.addAll(integralRecords);
        tableModel.fireTableDataChanged();
    }

    private void calculateSelectedRecord() {
        int selectedRow = integralTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Выберите строку для вычисления.", "Предупреждение",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        RecIntegral record = tableRecords.get(selectedRow);
        try {
            double result = calculateIntegral(record);
            record.setResult(result);
            tableModel.fireTableRowsUpdated(selectedRow, selectedRow);
        } catch (InvalidIntegralDataException ex) {
            showValidationError(ex);
        }
    }

    private double calculateIntegral(RecIntegral record) throws InvalidIntegralDataException {
        double lower = record.getLowerLimit();
        double upper = record.getUpperLimit();
        double step = record.getStep();

        RecIntegral.validateRange(lower, upper, step);

        double interval = upper - lower;
        if (interval <= 0) {
            throw new InvalidIntegralDataException(
                "Верхний предел должен быть больше нижнего предела."
            );
        }

        double total = 0.0;
        double current = lower;
        while (current < upper) {
            double next = Math.min(current + step, upper);
            total += (Math.cos(current) + Math.cos(next)) * (next - current) / 2.0;
            current = next;
        }
        return total;
    }

    private void showValidationError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Некорректные данные",
            JOptionPane.WARNING_MESSAGE);
    }
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            ex.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new Gui().setVisible(true));
    }

    private final class IntegralTableModel extends AbstractTableModel {

        private final String[] columns = {
            "Нижний предел", "Верхний предел", "Шаг", "Результат"
        };
        private final List<RecIntegral> records;

        private IntegralTableModel(List<RecIntegral> records) {
            this.records = records;
        }

        @Override
        public int getRowCount() {
            return records.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            RecIntegral record = records.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> record.getLowerLimit();
                case 1 -> record.getUpperLimit();
                case 2 -> record.getStep();
                case 3 -> record.hasResult() ? String.format("%.6f", record.getResult()) : "-";
                default -> "";
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return columnIndex < 3;
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            try {
                RecIntegral current = records.get(rowIndex);
                double parsedValue = parseEditableValue(String.valueOf(aValue));

                switch (columnIndex) {
                    case 0 -> current.setLowerLimit(parsedValue);
                    case 1 -> current.setUpperLimit(parsedValue);
                    case 2 -> current.setStep(parsedValue);
                    default -> {
                        return;
                    }
                }
                current.clearResult();
                fireTableRowsUpdated(rowIndex, rowIndex);
            } catch (InvalidIntegralDataException ex) {
                showValidationError(ex);
            }
        }

        private double parseEditableValue(String value) throws InvalidIntegralDataException {
            try {
                return Double.parseDouble(value.trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                throw new InvalidIntegralDataException(
                    "Поле должно содержать число в диапазоне от 0.000001 до 1000000."
                );
            }
        }
    }
}
