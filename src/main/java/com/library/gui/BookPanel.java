package com.library.gui;

import com.library.dao.BookDAO;
import com.library.model.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BookPanel extends JPanel { // 
    private final BookDAO dao = new BookDAO();
    private final JTextField id = Theme.field(10), title = Theme.field(18), author = Theme.field(15),
        category = Theme.field(12), quantity = Theme.field(6), search = Theme.field(18);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Book ID","Title","Author","Category","Quantity","Available"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public BookPanel() {
        setLayout(new BorderLayout(0, 16)); setOpaque(false);
        add(Theme.heading("Manage Books"), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14)); body.setOpaque(false);
        JPanel form = Theme.card(); form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(6,7,6,7); g.fill = GridBagConstraints.HORIZONTAL;
        addField(form,g,0,0,"Book ID",id); addField(form,g,1,0,"Title",title); addField(form,g,2,0,"Author",author);
        addField(form,g,0,1,"Category",category); addField(form,g,1,1,"Total quantity",quantity);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); buttons.setOpaque(false);
        JButton save=Theme.button("Add Book",Theme.BLUE), update=Theme.button("Update Selected",new Color(28,151,116)),
            delete=Theme.button("Delete Selected",new Color(190,65,65)), clear=Theme.button("Clear",new Color(105,116,132));
        save.addActionListener(e -> save(false)); update.addActionListener(e -> save(true));
        delete.addActionListener(e -> delete()); clear.addActionListener(e -> clear());
        buttons.add(save); buttons.add(update); buttons.add(delete); buttons.add(clear);
        g.gridx=0;g.gridy=2;g.gridwidth=3;form.add(buttons,g);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT)); searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search:")); searchBar.add(search);
        JButton find=Theme.button("Search",Theme.NAVY); find.addActionListener(e -> load()); searchBar.add(find);
        JPanel top = new JPanel(new BorderLayout(0,8)); top.setOpaque(false); top.add(form,BorderLayout.CENTER); top.add(searchBar,BorderLayout.SOUTH);
        body.add(top,BorderLayout.NORTH);
        styleTable(); body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> { if(!e.getValueIsAdjusting() && table.getSelectedRow()>=0) fillFromTable(); });
        load();
    }

    private void addField(JPanel p, GridBagConstraints g, int x, int y, String label, JTextField field) {
        JPanel wrap=new JPanel(new BorderLayout(0,5)); wrap.setOpaque(false); wrap.add(Theme.label(label),BorderLayout.NORTH); wrap.add(field,BorderLayout.CENTER);
        g.gridx=x;g.gridy=y;g.gridwidth=1; p.add(wrap,g);
    }
    private void styleTable() {
        table.setRowHeight(30); table.setFont(new Font("Segoe UI",Font.PLAIN,13)); table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
    private void load() {
        try { model.setRowCount(0); for(Book b:dao.getAll(search.getText())) model.addRow(new Object[]{b.getBookId(),b.getTitle(),b.getAuthor(),b.getCategory(),b.getQuantity(),b.getAvailable()}); }
        catch(Exception ex){ error(ex); }
    }
    private void save(boolean update) {
        try {
            String bookId=id.getText().trim(), t=title.getText().trim(), a=author.getText().trim(), c=category.getText().trim();
            int q=Integer.parseInt(quantity.getText().trim());
            if(bookId.isEmpty()||t.isEmpty()||a.isEmpty()||q<0) throw new IllegalArgumentException("Enter a valid ID, title, author and non-negative quantity.");
            if(update && table.getSelectedRow()<0) throw new IllegalArgumentException("Select a book from the table first.");
            int available=q;
            if(update) {
                int row=table.convertRowIndexToModel(table.getSelectedRow());
                int oldQty=(int)model.getValueAt(row,4), oldAvailable=(int)model.getValueAt(row,5);
                int borrowed=oldQty-oldAvailable;
                if(q<borrowed) throw new IllegalArgumentException("Total quantity cannot be less than copies currently issued ("+borrowed+").");
                available=q-borrowed;
            }
            dao.save(new Book(bookId,t,a,c,q,available),update);
            JOptionPane.showMessageDialog(this,update?"Book updated successfully.":"Book added successfully.");
            clear(); load();
        } catch(Exception ex){ error(ex); }
    }
    private void delete() {
        int row=table.getSelectedRow(); if(row<0){error("Select a book first.");return;}
        String bookId=model.getValueAt(table.convertRowIndexToModel(row),0).toString();
        if(JOptionPane.showConfirmDialog(this,"Delete book "+bookId+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            try{dao.delete(bookId);load();clear();}catch(Exception ex){error(ex);}
    }
    private void fillFromTable() {
        int r=table.convertRowIndexToModel(table.getSelectedRow());
        id.setText(model.getValueAt(r,0).toString()); title.setText(model.getValueAt(r,1).toString());
        author.setText(model.getValueAt(r,2).toString()); category.setText(String.valueOf(model.getValueAt(r,3)));
        quantity.setText(model.getValueAt(r,4).toString());
    }
    private void clear(){id.setText("");title.setText("");author.setText("");category.setText("");quantity.setText("");table.clearSelection();}
    private void error(Exception ex){error(ex.getMessage());}
    private void error(String message){JOptionPane.showMessageDialog(this,message,"Library system",JOptionPane.ERROR_MESSAGE);}
}
