package org.example;

import org.example.builder.SQLQueryBuilder;
import org.example.builder.QueryDirector;
import org.example.model.*;
import org.example.service.SQLGenerator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.*;
import java.util.List;

public class Main extends JFrame {

    // ================= COLORS =================

    private final Color BG = new Color(22, 26, 35);
    private final Color PANEL = new Color(34, 40, 52);
    private final Color PANEL2 = new Color(47, 55, 70);
    private final Color INPUT = new Color(39, 47, 62);

    private final Color BLUE = new Color(55, 125, 230);
    private final Color BLUE_HOVER = new Color(75, 145, 250);

    private final Color TEXT = new Color(245, 247, 252);
    private final Color MUTED = new Color(190, 199, 215);
    private final Color GREEN = new Color(110, 220, 160);
    private final Color BORDER = new Color(72, 83, 103);

    // ================= DATABASE =================

    private final Map<String, List<String>> schema =
            new LinkedHashMap<>();

    // ================= COMPONENTS =================

    private JComboBox<String> tableCombo;
    private JTextField aliasField;

    private JList<String> columnList;
    private DefaultListModel<String> columnModel;

    private JComboBox<String> aggregateColumn;
    private JComboBox<AggregateFunction> functionCombo;
    private JTextField aggregateAlias;

    private JPanel joinsPanel;
    private JPanel conditionsPanel;

    private final List<JoinRow> joinRows = new ArrayList<>();
    private final List<ConditionRow> conditionRows = new ArrayList<>();

    private final List<AggregateSelection> aggregates =
            new ArrayList<>();

    private JTextField groupByField;
    private JTextField havingColumnField;
    private JComboBox<String> havingOperator;
    private JTextField havingValueField;

    private JTextField orderColumnField;
    private JComboBox<String> orderDirection;

    private JCheckBox limitCheck;
    private JTextField limitField;
    private JTextField offsetField;

    private JTextArea sqlArea;
    private JTextArea parameterArea;

    private JLabel statusLabel;

    // ================= CONSTRUCTOR =================

    public Main() {

        setTitle("SQL Query Builder Pro");

        setSize(1500, 950);
        setMinimumSize(new Dimension(1100, 750));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeSchema();
        createInterface();
    }

    // ================= DATABASE SCHEMA =================

    private void initializeSchema() {

        schema.put("users", Arrays.asList(
                "id", "name", "email", "age",
                "status", "created_at", "department_id"
        ));

        schema.put("orders", Arrays.asList(
                "id", "user_id", "total",
                "status", "created_at"
        ));

        schema.put("order_items", Arrays.asList(
                "id", "order_id", "product_id",
                "quantity", "price"
        ));

        schema.put("products", Arrays.asList(
                "id", "name", "price",
                "category_id", "supplier_id", "status"
        ));

        schema.put("categories", Arrays.asList(
                "id", "name", "description"
        ));

        schema.put("payments", Arrays.asList(
                "id", "order_id", "amount",
                "payment_method", "payment_date", "status"
        ));

        schema.put("employees", Arrays.asList(
                "id", "name", "salary",
                "department_id", "manager_id"
        ));

        schema.put("departments", Arrays.asList(
                "id", "name", "location"
        ));

        schema.put("suppliers", Arrays.asList(
                "id", "name", "email", "phone"
        ));

        schema.put("customers", Arrays.asList(
                "id", "name", "email", "address"
        ));
    }

    // ================= MAIN INTERFACE =================

    private void createInterface() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        root.add(createHeader(), BorderLayout.NORTH);

        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createSidebar(),
                createWorkspace()
        );

        mainSplit.setDividerLocation(260);
        mainSplit.setDividerSize(6);
        mainSplit.setBorder(null);
        mainSplit.setContinuousLayout(true);
        mainSplit.setBackground(BG);

        root.add(mainSplit, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(new Color(18, 22, 30));
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        titlePanel.setBackground(header.getBackground());

        JLabel title = new JLabel("SQL QUERY BUILDER PRO");

        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Advanced SQL Construction Environment"
        );

        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        actions.setBackground(header.getBackground());

        JButton example = button("Complex Example", PANEL2);
        JButton clear = button("Clear All", PANEL2);
        JButton generate = button("Generate SQL", BLUE);

        example.addActionListener(e -> loadComplexExample());
        clear.addActionListener(e -> clearAll());
        generate.addActionListener(e -> generateQuery());

        actions.add(example);
        actions.add(clear);
        actions.add(generate);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout(0, 15));

        sidebar.setBackground(PANEL);
        sidebar.setBorder(new EmptyBorder(20, 15, 18, 15));
        sidebar.setPreferredSize(new Dimension(260, 500));

        JLabel databaseTitle = label(
                "DATABASE EXPLORER", 14, true
        );

        DefaultMutableTreeNode root =
                new DefaultMutableTreeNode("Dormitory Database");

        for (Map.Entry<String, List<String>> entry : schema.entrySet()) {

            DefaultMutableTreeNode table =
                    new DefaultMutableTreeNode(entry.getKey());

            for (String column : entry.getValue()) {
                table.add(new DefaultMutableTreeNode(column));
            }

            root.add(table);
        }

        JTree tree = new JTree(root);

        tree.setBackground(PANEL);
        tree.setForeground(TEXT);
        tree.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.setRowHeight(25);

        tree.setCellRenderer(new DefaultTreeCellRenderer() {

            @Override
            public Component getTreeCellRendererComponent(
                    JTree tree,
                    Object value,
                    boolean selected,
                    boolean expanded,
                    boolean leaf,
                    int row,
                    boolean hasFocus) {

                super.getTreeCellRendererComponent(
                        tree,
                        value,
                        selected,
                        expanded,
                        leaf,
                        row,
                        hasFocus
                );

                setBackgroundNonSelectionColor(PANEL);
                setBackgroundSelectionColor(new Color(55, 90, 145));

                setTextNonSelectionColor(TEXT);
                setTextSelectionColor(Color.WHITE);

                return this;
            }
        });

        tree.addTreeSelectionListener(e -> {

            Object selected = tree.getLastSelectedPathComponent();

            if (selected == null) return;

            DefaultMutableTreeNode node =
                    (DefaultMutableTreeNode) selected;

            if (node.isLeaf() && node.getParent() != null) {

                String table = node.getParent().toString();
                String column = node.toString();

                if (schema.containsKey(table)) {
                    tableCombo.setSelectedItem(table);
                    columnList.setSelectedValue(column, true);
                }

            } else if (node.getParent() == root) {

                tableCombo.setSelectedItem(node.toString());
            }
        });

        JScrollPane treeScroll = new JScrollPane(tree);

        treeScroll.setBorder(null);
        treeScroll.getViewport().setBackground(PANEL);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PANEL);

        JLabel tablesLabel = label("TABLES AND COLUMNS", 12, true);
        tablesLabel.setForeground(MUTED);

        top.add(databaseTitle, BorderLayout.NORTH);
        top.add(tablesLabel, BorderLayout.SOUTH);

        JPanel bottom = new JPanel();
        bottom.setLayout(
                new BoxLayout(bottom, BoxLayout.Y_AXIS)
        );

        bottom.setBackground(PANEL);

        JLabel pattern = label("DESIGN PATTERN", 12, true);
        pattern.setForeground(MUTED);

        JLabel patternName = label("Builder Pattern", 15, true);

        JLabel description = label(
                "Step-by-step SQL query construction",
                12, false
        );

        bottom.add(pattern);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(patternName);
        bottom.add(Box.createVerticalStrut(5));
        bottom.add(description);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(treeScroll, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    // ================= WORKSPACE =================

    private JPanel createWorkspace() {

        JPanel workspace = new JPanel(new BorderLayout(0, 10));

        workspace.setBackground(BG);
        workspace.setBorder(new EmptyBorder(15, 15, 12, 15));

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(PANEL);
        tabs.setForeground(TEXT);

        tabs.addTab("SELECT", createSelectTab());
        tabs.addTab("JOINS", createJoinsTab());
        tabs.addTab("FILTERS", createFiltersTab());
        tabs.addTab("GROUPING & SORTING", createGroupingTab());

        JPanel editor = createSQLEditor();

        JSplitPane vertical = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                tabs,
                editor
        );

        vertical.setDividerLocation(440);
        vertical.setDividerSize(7);
        vertical.setBorder(null);
        vertical.setContinuousLayout(true);

        workspace.add(vertical, BorderLayout.CENTER);

        statusLabel = label("Ready", 12, true);
        statusLabel.setForeground(GREEN);

        JPanel status = new JPanel(new BorderLayout());

        status.setBackground(PANEL);
        status.setBorder(new EmptyBorder(9, 12, 9, 12));

        status.add(statusLabel, BorderLayout.WEST);

        workspace.add(status, BorderLayout.SOUTH);

        return workspace;
    }

    // ================= SELECT TAB =================

    private JPanel createSelectTab() {

        JPanel panel = baseTab();

        // SOURCE TABLE

        JPanel tablePanel = section("SOURCE TABLE");

        tableCombo = new JComboBox<>(
                schema.keySet().toArray(new String[0])
        );

        styleCombo(tableCombo);

        aliasField = new JTextField("u", 12);
        styleField(aliasField);

        tablePanel.add(label("Table:", 13, true));
        tablePanel.add(tableCombo);

        tablePanel.add(label("Alias:", 13, true));
        tablePanel.add(aliasField);

        // SELECT COLUMNS

        JPanel columnsPanel = section("SELECT COLUMNS");

        columnModel = new DefaultListModel<>();

        columnList = new JList<>(columnModel);

        columnList.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );

        columnList.setBackground(INPUT);
        columnList.setForeground(TEXT);
        columnList.setSelectionBackground(BLUE);
        columnList.setSelectionForeground(Color.WHITE);

        columnList.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        columnList.setFixedCellHeight(27);

        JScrollPane columnScroll = new JScrollPane(columnList);

        columnScroll.setPreferredSize(new Dimension(450, 155));
        columnScroll.setBorder(
                BorderFactory.createLineBorder(BORDER)
        );

        JButton selectAll = button("Select All", PANEL2);

        selectAll.addActionListener(e -> {

            if (!columnModel.isEmpty()) {
                columnList.setSelectionInterval(
                        0, columnModel.size() - 1
                );
            }
        });

        JButton deselect = button("Deselect", PANEL2);

        deselect.addActionListener(e ->
                columnList.clearSelection()
        );

        columnsPanel.add(columnScroll);
        columnsPanel.add(selectAll);
        columnsPanel.add(deselect);

        // AGGREGATE FUNCTIONS

        JPanel aggregatePanel = section("AGGREGATE FUNCTIONS");

        functionCombo = new JComboBox<>(
                AggregateFunction.values()
        );

        aggregateColumn = new JComboBox<>();

        aggregateAlias = new JTextField("total_value", 12);

        styleCombo(functionCombo);
        styleCombo(aggregateColumn);
        styleField(aggregateAlias);

        JButton addAggregate = button("+ Add Aggregate", BLUE);

        addAggregate.addActionListener(e -> {

            String column =
                    (String) aggregateColumn.getSelectedItem();

            String alias = aggregateAlias.getText().trim();

            if (column == null || alias.isEmpty()) {
                showError("Enter an aggregate column and alias.");
                return;
            }

            aggregates.add(new AggregateSelection(
                    (AggregateFunction) functionCombo.getSelectedItem(),
                    getAlias() + "." + column,
                    alias
            ));

            statusLabel.setText(
                    "Aggregate added: " + alias
            );
        });

        aggregatePanel.add(functionCombo);
        aggregatePanel.add(aggregateColumn);
        aggregatePanel.add(aggregateAlias);
        aggregatePanel.add(addAggregate);

        tableCombo.addActionListener(e -> updateAggregateColumns());

        updateColumns();
        updateAggregateColumns();

        panel.add(tablePanel);
        panel.add(columnsPanel);
        panel.add(aggregatePanel);

        return panel;
    }

    private void updateAggregateColumns() {

        if (aggregateColumn == null) return;

        aggregateColumn.removeAllItems();

        String table = (String) tableCombo.getSelectedItem();

        if (table != null && schema.containsKey(table)) {

            for (String column : schema.get(table)) {
                aggregateColumn.addItem(column);
            }
        }
    }

    // ================= JOINS TAB =================

    private JPanel createJoinsTab() {

        JPanel panel = baseTab();

        JPanel info = section("TABLE RELATIONSHIPS");

        info.add(label(
                "Connect multiple tables using SQL JOIN operations.",
                13, false
        ));

        joinsPanel = new JPanel();

        joinsPanel.setLayout(
                new BoxLayout(joinsPanel, BoxLayout.Y_AXIS)
        );

        joinsPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(joinsPanel);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);

        JButton add = button("+ Add JOIN", BLUE);

        add.addActionListener(e -> addJoinRow());

        panel.add(info);
        panel.add(scroll);
        panel.add(add);

        return panel;
    }

    private void addJoinRow() {

        JoinRow row = new JoinRow();

        joinRows.add(row);
        joinsPanel.add(row.panel);

        joinsPanel.revalidate();
        joinsPanel.repaint();
    }

    // ================= FILTERS TAB =================

    private JPanel createFiltersTab() {

        JPanel panel = baseTab();

        JPanel info = section("WHERE CONDITIONS");

        info.add(label(
                "Create conditions using SQL operators and logical expressions.",
                13, false
        ));

        conditionsPanel = new JPanel();

        conditionsPanel.setLayout(
                new BoxLayout(conditionsPanel, BoxLayout.Y_AXIS)
        );

        conditionsPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(conditionsPanel);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);

        JButton add = button("+ Add Condition", BLUE);
        JButton remove = button("- Remove Last", PANEL2);

        add.addActionListener(e -> addConditionRow());
        remove.addActionListener(e -> removeConditionRow());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        actions.setBackground(BG);

        actions.add(add);
        actions.add(remove);

        addConditionRow();

        panel.add(info);
        panel.add(scroll);
        panel.add(actions);

        return panel;
    }

    private void addConditionRow() {

        ConditionRow row = new ConditionRow();

        conditionRows.add(row);
        conditionsPanel.add(row.panel);

        conditionsPanel.revalidate();
        conditionsPanel.repaint();
    }

    private void removeConditionRow() {

        if (conditionRows.isEmpty()) return;

        ConditionRow row = conditionRows.remove(
                conditionRows.size() - 1
        );

        conditionsPanel.remove(row.panel);

        conditionsPanel.revalidate();
        conditionsPanel.repaint();
    }

    // ================= GROUPING TAB =================

    private JPanel createGroupingTab() {

        JPanel panel = baseTab();

        // GROUP BY

        JPanel groupPanel = section("GROUP BY");

        groupByField = new JTextField(35);
        styleField(groupByField);

        groupPanel.add(label(
                "Columns (comma-separated):",
                13, true
        ));

        groupPanel.add(groupByField);

        // HAVING

        JPanel havingPanel = section("HAVING");

        havingColumnField = new JTextField(15);

        havingOperator = new JComboBox<>(
                new String[]{"=", ">", "<", ">=", "<=", "!="}
        );

        havingValueField = new JTextField(12);

        styleField(havingColumnField);
        styleField(havingValueField);
        styleCombo(havingOperator);

        havingPanel.add(label("Expression:", 13, true));
        havingPanel.add(havingColumnField);
        havingPanel.add(havingOperator);
        havingPanel.add(havingValueField);

        // ORDER BY

        JPanel orderPanel = section("ORDER BY");

        orderColumnField = new JTextField(18);

        orderDirection = new JComboBox<>(
                new String[]{"ASC", "DESC"}
        );

        styleField(orderColumnField);
        styleCombo(orderDirection);

        orderPanel.add(label("Column:", 13, true));
        orderPanel.add(orderColumnField);
        orderPanel.add(orderDirection);

        // LIMIT

        JPanel limitPanel = section("LIMIT / OFFSET");

        limitCheck = new JCheckBox("Enable LIMIT");

        limitCheck.setForeground(TEXT);
        limitCheck.setBackground(PANEL);
        limitCheck.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        limitField = new JTextField("20", 8);
        offsetField = new JTextField("0", 8);

        styleField(limitField);
        styleField(offsetField);

        limitPanel.add(limitCheck);
        limitPanel.add(label("Limit:", 13, true));
        limitPanel.add(limitField);
        limitPanel.add(label("Offset:", 13, true));
        limitPanel.add(offsetField);

        panel.add(groupPanel);
        panel.add(havingPanel);
        panel.add(orderPanel);
        panel.add(limitPanel);

        return panel;
    }

    // ================= SQL EDITOR =================

    private JPanel createSQLEditor() {

        JPanel editor = new JPanel(new BorderLayout(0, 10));

        editor.setBackground(PANEL);
        editor.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(PANEL);

        JLabel title = label("GENERATED SQL", 14, true);

        JButton copy = button("Copy SQL", BLUE);

        copy.addActionListener(e -> copySQL());

        header.add(title, BorderLayout.WEST);
        header.add(copy, BorderLayout.EAST);

        // SQL TEXT AREA

        sqlArea = new JTextArea();

        sqlArea.setEditable(false);

        sqlArea.setBackground(new Color(17, 21, 29));
        sqlArea.setForeground(new Color(160, 230, 185));
        sqlArea.setCaretColor(Color.WHITE);

        sqlArea.setFont(
                new Font("Consolas", Font.PLAIN, 15)
        );

        sqlArea.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        sqlArea.setLineWrap(false);

        JScrollPane sqlScroll = new JScrollPane(sqlArea);

        sqlScroll.setBorder(
                BorderFactory.createLineBorder(BORDER)
        );

        // PARAMETERS

        JPanel parametersPanel = new JPanel(
                new BorderLayout(5, 8)
        );

        parametersPanel.setBackground(PANEL);
        parametersPanel.setPreferredSize(
                new Dimension(240, 100)
        );

        JLabel parameterTitle = label(
                "QUERY PARAMETERS", 12, true
        );

        parameterArea = new JTextArea();

        parameterArea.setEditable(false);
        parameterArea.setBackground(PANEL2);
        parameterArea.setForeground(TEXT);

        parameterArea.setFont(
                new Font("Consolas", Font.PLAIN, 14)
        );

        parameterArea.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        JScrollPane parameterScroll =
                new JScrollPane(parameterArea);

        parameterScroll.setBorder(null);

        parametersPanel.add(
                parameterTitle,
                BorderLayout.NORTH
        );

        parametersPanel.add(
                parameterScroll,
                BorderLayout.CENTER
        );

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                sqlScroll,
                parametersPanel
        );

        split.setResizeWeight(0.8);
        split.setDividerLocation(0.8);
        split.setDividerSize(6);
        split.setBorder(null);

        editor.add(header, BorderLayout.NORTH);
        editor.add(split, BorderLayout.CENTER);

        return editor;
    }

    // ================= GENERATE QUERY =================

    private void generateQuery() {

        try {

            String table = (String) tableCombo.getSelectedItem();

            SQLQueryBuilder builder = new SQLQueryBuilder();

            builder.from(table, getAlias());

            // SELECT

            List<String> selectedColumns =
                    columnList.getSelectedValuesList();

            List<String> finalColumns = new ArrayList<>();

            for (String column : selectedColumns) {

                finalColumns.add(
                        getAlias() + "." + column
                );
            }

            if (!finalColumns.isEmpty()) {

                builder.select(
                        finalColumns.toArray(new String[0])
                );
            }

            // AGGREGATES

            for (AggregateSelection aggregate : aggregates) {

                builder.selectAggregate(
                        aggregate.function,
                        aggregate.column,
                        aggregate.alias
                );
            }

            if (finalColumns.isEmpty() && aggregates.isEmpty()) {

                throw new IllegalArgumentException(
                        "Select at least one column or aggregate function."
                );
            }

            // JOINS

            for (JoinRow row : joinRows) {

                String joinTable =
                        (String) row.tableCombo.getSelectedItem();

                String alias = row.aliasField.getText().trim();
                String left = row.leftField.getText().trim();
                String right = row.rightField.getText().trim();

                if (joinTable == null
                        || alias.isEmpty()
                        || left.isEmpty()
                        || right.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Complete all JOIN fields."
                    );
                }

                builder.join(new Join(
                        (JoinType) row.typeCombo.getSelectedItem(),
                        joinTable,
                        alias,
                        left,
                        right
                ));
            }

            // WHERE

            for (ConditionRow row : conditionRows) {

                String column =
                        row.columnField.getText().trim();

                String value =
                        row.valueField.getText().trim();

                if (column.isEmpty() && value.isEmpty()) {
                    continue;
                }

                if (column.isEmpty() || value.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Complete all WHERE conditions."
                    );
                }

                builder.where(new Condition(
                        column,
                        (String) row.operatorCombo.getSelectedItem(),
                        value,
                        (String) row.logicCombo.getSelectedItem()
                ));
            }

            // GROUP BY

            String group = groupByField.getText().trim();

            if (!group.isEmpty()) {

                String[] columns = group.split(",");

                for (int i = 0; i < columns.length; i++) {
                    columns[i] = columns[i].trim();
                }

                builder.groupBy(columns);
            }

            // HAVING

            String havingColumn =
                    havingColumnField.getText().trim();

            if (!havingColumn.isEmpty()) {

                String value =
                        havingValueField.getText().trim();

                if (value.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Enter HAVING value."
                    );
                }

                builder.having(new Condition(
                        havingColumn,
                        (String) havingOperator.getSelectedItem(),
                        value,
                        "AND"
                ));
            }

            // ORDER BY

            String order = orderColumnField.getText().trim();

            if (!order.isEmpty()) {

                builder.orderBy(new OrderBy(
                        order,
                        (String) orderDirection.getSelectedItem()
                ));
            }

            // LIMIT / OFFSET

            if (limitCheck.isSelected()) {

                builder.limit(
                        Integer.parseInt(limitField.getText().trim())
                );

                builder.offset(
                        Integer.parseInt(offsetField.getText().trim())
                );
            }

            // SQL GENERATION

            SQLGenerator generator = new SQLGenerator(builder);

            String sql = generator.generate();

            sqlArea.setText(sql);

            List<Object> parameters =
                    generator.getParameters();

            StringBuilder output = new StringBuilder();

            if (parameters.isEmpty()) {

                output.append("No parameters.");

            } else {

                for (int i = 0; i < parameters.size(); i++) {

                    output.append(i + 1)
                            .append(". ")
                            .append(parameters.get(i))
                            .append("\n");
                }
            }

            parameterArea.setText(output.toString());

            statusLabel.setText(
                    "SQL query generated successfully."
            );

        } catch (Exception ex) {

            showError(ex.getMessage());

            statusLabel.setText(
                    "Query generation failed."
            );
        }
    }

    // ================= COMPLEX EXAMPLE =================

    private void loadComplexExample() {

        try {

            QueryDirector director = new QueryDirector();

            SQLQueryBuilder builder =
                    director.createComplexQuery();

            SQLGenerator generator =
                    new SQLGenerator(builder);

            sqlArea.setText(generator.generate());

            List<Object> parameters =
                    generator.getParameters();

            StringBuilder output = new StringBuilder();

            for (int i = 0; i < parameters.size(); i++) {

                output.append(i + 1)
                        .append(". ")
                        .append(parameters.get(i))
                        .append("\n");
            }

            if (parameters.isEmpty()) {
                output.append("No parameters.");
            }

            parameterArea.setText(output.toString());

            statusLabel.setText(
                    "Complex example loaded successfully."
            );

        } catch (Exception ex) {

            showError(ex.getMessage());
        }
    }

    // ================= UPDATE COLUMNS =================

    private void updateColumns() {

        if (columnModel == null) return;

        columnModel.clear();

        String table = (String) tableCombo.getSelectedItem();

        if (table != null && schema.containsKey(table)) {

            for (String column : schema.get(table)) {
                columnModel.addElement(column);
            }
        }
    }

    private String getAlias() {

        String alias = aliasField.getText().trim();

        if (!alias.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {

            throw new IllegalArgumentException(
                    "Invalid table alias."
            );
        }

        return alias;
    }

    // ================= CLEAR =================

    private void clearAll() {

        columnList.clearSelection();

        aggregates.clear();

        joinRows.clear();
        joinsPanel.removeAll();

        conditionRows.clear();
        conditionsPanel.removeAll();

        addConditionRow();

        groupByField.setText("");
        havingColumnField.setText("");
        havingValueField.setText("");

        orderColumnField.setText("");

        limitCheck.setSelected(false);
        limitField.setText("20");
        offsetField.setText("0");

        sqlArea.setText("");
        parameterArea.setText("");

        joinsPanel.revalidate();
        joinsPanel.repaint();

        conditionsPanel.revalidate();
        conditionsPanel.repaint();

        statusLabel.setText("All fields cleared.");
    }

    // ================= COPY SQL =================

    private void copySQL() {

        String sql = sqlArea.getText();

        if (sql.isBlank()) {

            showError("There is no SQL query to copy.");
            return;
        }

        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(
                        new StringSelection(sql),
                        null
                );

        statusLabel.setText(
                "SQL copied to clipboard."
        );
    }

    // ================= UI COMPONENTS =================

    private JPanel baseTab() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(BG);
        panel.setBorder(
                new EmptyBorder(18, 18, 18, 18)
        );

        return panel;
    }

    private JPanel section(String title) {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 14, 14)
        );

        panel.setBackground(PANEL);

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        title,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13),
                        new Color(145, 190, 255)
                )
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 280)
        );

        return panel;
    }

    private JLabel label(
            String text,
            int size,
            boolean bold
    ) {

        JLabel label = new JLabel(text);

        label.setForeground(TEXT);

        label.setFont(new Font(
                "Segoe UI",
                bold ? Font.BOLD : Font.PLAIN,
                size
        ));

        return label;
    }

    // ================= BUTTON STYLE =================

    private JButton button(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(color);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(11, 18, 11, 18)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        button.setMinimumSize(
                new Dimension(100, 38)
        );

        button.setPreferredSize(
                new Dimension(
                        Math.max(110, button.getPreferredSize().width),
                        42
                )
        );

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(BLUE_HOVER);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // ================= FIELD STYLE =================

    private void styleField(JTextField field) {

        field.setBackground(INPUT);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);

        field.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        field.setBorder(
                new CompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(8, 9, 8, 9)
                )
        );

        field.setPreferredSize(
                new Dimension(
                        Math.max(100, field.getPreferredSize().width),
                        38
                )
        );
    }

    // ================= COMBO STYLE =================

    private void styleCombo(JComboBox<?> combo) {

        combo.setBackground(INPUT);
        combo.setForeground(Color.WHITE);

        combo.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        combo.setFocusable(true);

        combo.setPreferredSize(
                new Dimension(
                        Math.max(130, combo.getPreferredSize().width),
                        38
                )
        );

        combo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                );

                setBackground(isSelected ? BLUE : INPUT);
                setForeground(Color.WHITE);

                setBorder(
                        new EmptyBorder(5, 8, 5, 8)
                );

                return this;
            }
        });
    }

    // ================= ERROR =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null ? "Unknown error" : message,
                "SQL Builder Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ================= JOIN ROW =================

    class JoinRow {

        JPanel panel;

        JComboBox<JoinType> typeCombo;
        JComboBox<String> tableCombo;

        JTextField aliasField;
        JTextField leftField;
        JTextField rightField;

        JoinRow() {

            panel = section("JOIN CONFIGURATION");

            typeCombo = new JComboBox<>(
                    JoinType.values()
            );

            tableCombo = new JComboBox<>(
                    schema.keySet().toArray(new String[0])
            );

            aliasField = new JTextField("t", 5);
            leftField = new JTextField("u.id", 9);
            rightField = new JTextField("t.user_id", 9);

            styleCombo(typeCombo);
            styleCombo(tableCombo);

            styleField(aliasField);
            styleField(leftField);
            styleField(rightField);

            panel.add(typeCombo);
            panel.add(tableCombo);

            panel.add(label("Alias:", 12, true));
            panel.add(aliasField);

            panel.add(label("Left column:", 12, true));
            panel.add(leftField);

            panel.add(label("Right column:", 12, true));
            panel.add(rightField);
        }
    }

    // ================= CONDITION ROW =================

    class ConditionRow {

        JPanel panel;

        JTextField columnField;
        JComboBox<String> operatorCombo;
        JTextField valueField;
        JComboBox<String> logicCombo;

        ConditionRow() {

            panel = section("CONDITION");

            columnField = new JTextField(13);
            valueField = new JTextField(13);

            operatorCombo = new JComboBox<>(
                    new String[]{
                            "=", "!=", ">", "<",
                            ">=", "<=", "LIKE", "IN", "NOT IN"
                    }
            );

            logicCombo = new JComboBox<>(
                    new String[]{"AND", "OR"}
            );

            styleField(columnField);
            styleField(valueField);

            styleCombo(operatorCombo);
            styleCombo(logicCombo);

            panel.add(label("Column:", 12, true));
            panel.add(columnField);

            panel.add(operatorCombo);

            panel.add(label("Value:", 12, true));
            panel.add(valueField);

            panel.add(logicCombo);
        }
    }

    // ================= AGGREGATE DATA =================

    private static class AggregateSelection {

        AggregateFunction function;
        String column;
        String alias;

        AggregateSelection(
                AggregateFunction function,
                String column,
                String alias
        ) {

            this.function = function;
            this.column = column;
            this.alias = alias;
        }
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getCrossPlatformLookAndFeelClassName()
                );

            } catch (Exception ignored) {
            }

            // BUTTONS

            UIManager.put(
                    "Button.background",
                    new Color(47, 55, 70)
            );

            UIManager.put(
                    "Button.foreground",
                    Color.WHITE
            );

            UIManager.put(
                    "Button.select",
                    new Color(55, 125, 230)
            );

            UIManager.put(
                    "Button.focus",
                    new Color(55, 125, 230)
            );

            // TABS

            UIManager.put(
                    "TabbedPane.background",
                    new Color(34, 40, 52)
            );

            UIManager.put(
                    "TabbedPane.foreground",
                    Color.WHITE
            );

            UIManager.put(
                    "TabbedPane.selected",
                    new Color(55, 90, 145)
            );

            // TEXT FIELDS

            UIManager.put(
                    "TextField.background",
                    new Color(39, 47, 62)
            );

            UIManager.put(
                    "TextField.foreground",
                    Color.WHITE
            );

            UIManager.put(
                    "TextField.caretForeground",
                    Color.WHITE
            );

            // COMBO BOXES

            UIManager.put(
                    "ComboBox.background",
                    new Color(39, 47, 62)
            );

            UIManager.put(
                    "ComboBox.foreground",
                    Color.WHITE
            );

            new Main().setVisible(true);
        });
    }
}