package com.library.gui;

import com.library.dao.IssueDAO;
import com.library.model.IssueRecord;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReturnPanel extends JPanel {
    private final IssueDAO dao=new IssueDAO();
    private final JTextField search=Theme.field(18);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Issue ID","Student ID","Student","Book ID","Book title","Issue date","Due date","Status"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);

    public ReturnPanel(){
        setOpaque(false);setLayout(new BorderLayout(0,15));add(Theme.heading("Return Books"),BorderLayout.NORTH);
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        JPanel searchBar=new JPanel(new FlowLayout(FlowLayout.RIGHT));searchBar.setOpaque(false);searchBar.add(new JLabel("Search active loans:"));searchBar.add(search);
        JButton find=Theme.button("Search",Theme.NAVY);find.addActionListener(e->load());searchBar.add(find);top.add(searchBar,BorderLayout.NORTH);
        JButton ret=Theme.button("Return Selected Book",new Color(28,151,116));ret.addActionListener(e->returnSelected());
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);actions.add(ret);top.add(actions,BorderLayout.SOUTH);
        table.setRowHeight(30);table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        table.setRowHeight(30);table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        JPanel body=new JPanel(new BorderLayout(0,10));body.setOpaque(false);
        body.add(top,BorderLayout.NORTH);
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
        load();
    }
    private void load(){
        try{model.setRowCount(0);for(IssueRecord r:dao.getRecords(search.getText(),true))
            model.addRow(new Object[]{r.getIssueId(),r.getStudentId(),r.getStudentName(),r.getBookId(),r.getBookTitle(),r.getIssueDate(),r.getDueDate(),r.getStatus()});}
        catch(Exception e){error(e);}
    }
    private void returnSelected(){
        int row=table.getSelectedRow();if(row<0){error(new Exception("Select an active issue record first."));return;}
        int issueId=Integer.parseInt(model.getValueAt(table.convertRowIndexToModel(row),0).toString());
        if(JOptionPane.showConfirmDialog(this,"Confirm return for issue #"+issueId+"?","Return book",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            try{dao.returnBook(issueId);JOptionPane.showMessageDialog(this,"Book returned successfully.");load();}
            catch(Exception e){error(e);}
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Return book",JOptionPane.ERROR_MESSAGE);}
}
