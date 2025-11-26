/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import Model.Dao.PresupuestosDAO;
import Model.Dao.JdbcPresupuestosDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

//personalizar tabla
import java.awt.Color;
import java.awt.Font;
import java.awt.Component;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;


public class PresupuestosView extends javax.swing.JFrame {

     private final PresupuestosDAO dao = new JdbcPresupuestosDAO();
    private DefaultTableModel model;
    private boolean cargando = false;
    
    public PresupuestosView() {
        initComponents();
        setTitle("Presupuestos");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        
        configurarTabla();
        cargarComboVehiculos();
        refrescar(); 
        estilizarTabla();
        
    }
    
    
    private void configurarTabla(){
        model = new DefaultTableModel (new Object[][]{}, new String[]{
            "Tipo","Descripcion","Cant/Horas","Precio","Subtotal"
        }){
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
        tblDetalle.setModel(model);
        tblDetalle.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
    
        private void cargarComboVehiculos(){
        cargando = true;
        try{
            cboVehiculo.removeAllItems();
            for (String dom : dao.vehiculosConItems()) cboVehiculo.addItem(dom);
            if(cboVehiculo.getItemCount()>0 && cboVehiculo.getSelectedIndex()<0){
                cboVehiculo.setSelectedIndex(0);
            }
        } finally {
            cargando = false;
        }
    }
    
    //LOGICA
    
    private String domSel() {
        Object it = cboVehiculo.getSelectedItem();
        return it == null ? "" : it.toString();
    }
    
    private void refrescar(){
        model.setRowCount(0);
        String dom = domSel();
        if(dom.isEmpty()){
            setTotales(BigDecimal.ZERO, BigDecimal.ZERO);
            lblEstado.setText("Estado: -");
            btnCompletar.setEnabled(false);
            return;
        }
        
        //asegurarnos fila de presupuesto y recalcular totales desde nuestro item
        
        dao.asegurarPresupuesto(dom);
        List<Object[]> filas = dao.itemsPorVehiculo(dom);
        for ( Object[] f : filas) model.addRow(f);
        
        BigDecimal tCh = dao.totalChapa(dom).setScale(2,RoundingMode.HALF_UP);        
        BigDecimal tMe = dao.totalChapa(dom).setScale(2,RoundingMode.HALF_UP);    
        
        dao.actualizarTotales(dom,tCh, tMe); //guardar los totales en la tabla
        setTotales(tCh,tMe);
        
        String estado = dao.obtenerEstado(dom);
        if (estado == null) estado = "BORRADOR"; //por las dudas siempre validamos
        lblEstado.setText ( "Estado: "+ estado);
        btnCompletar.setEnabled(!"COMPLETO".equalsIgnoreCase(estado));
        
    }
    
    private void setTotales (BigDecimal totalChapa, BigDecimal totalMecanica) {
        BigDecimal totalGeneral = totalChapa.add(totalMecanica).setScale(2, RoundingMode.HALF_UP);
        lblTotalChapa.setText("$ "+ totalChapa);
        lblTotalMecanica.setText("$ "+ totalMecanica);
        lblTotalGeneral.setText("$ "+ totalGeneral);
    }
    
    private void exportarCSV(){
        if(model.getRowCount() ==0){
            JOptionPane.showMessageDialog(this, "No hay datos para exportar");
            return;
        }
        
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("Presupuesto"+ domSel() + ".csv"));
        if(fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION){
            try(FileWriter w = new FileWriter(fc.getSelectedFile())){
                //encabezados
                for (int c=0;c<model.getColumnCount();c++){
                    if(c>0) w.write(";");
                    w.write(model.getColumnName(c));
                }
                w.write("\n");
                //filas
                for(int r=0;r<model.getRowCount();r++){
                    for(int c=0;c<model.getColumnCount();c++){
                        if (c>0) w.write(";");
                        Object val = model.getValueAt(r, c);
                        w.write(val==null? "" : val.toString());
                    }
                    w.write("\n");
                }
                //totales y el estado
                w.write("\n");
                w.write(lblEstado.getText()+"\n");
                w.write(lblTotalChapa.getText()+"\n");
                w.write(lblTotalMecanica.getText()+"\n");
                w.write(lblTotalGeneral.getText()+"\n");
                JOptionPane.showMessageDialog(this, "Exportado OK");
            }catch (Exception ex){
                JOptionPane.showMessageDialog(this, "Error exportando: "+ ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
        private void estilizarTabla() {

        // ESTILO OSCURO
        tblDetalle.setBackground(new Color(35, 35, 35));
        tblDetalle.setForeground(Color.WHITE);
        tblDetalle.setSelectionBackground(new Color(153, 153, 153));
        tblDetalle.setSelectionForeground(Color.WHITE);
        tblDetalle.setGridColor(new Color(80, 80, 80));

        // Header
        JTableHeader header = tblDetalle.getTableHeader();
        header.setOpaque(false);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                c.setBackground(new Color(20, 20, 20));  
                c.setForeground(Color.WHITE);            
                setHorizontalAlignment(LEFT);
                return c;
            }
        });
        
        //tblVehiculos.setShowHorizontalLines(true);
        //tblVehiculos.setShowVerticalLines(true);
        

        // Scroll oscuro
        jScrollPane1.getViewport().setBackground(new Color(35, 35, 35));
        jScrollPane1.setBorder(BorderFactory.createLineBorder(new Color(20, 20, 20)));
        
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        lblTotalChapa = new javax.swing.JLabel();
        lblTotalMecanica = new javax.swing.JLabel();
        lblTotalGeneral = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        cboVehiculo = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        bntRecalcular = new javax.swing.JButton();
        btnCompletar = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        jLabel1.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Chapa y pintura");

        jLabel2.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("genera un presupuesto");

        jPanel2.setBackground(new java.awt.Color(15, 15, 15));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));

        jLabel3.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Total chapa:");

        jLabel4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Total mecanica:");

        jLabel5.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Total general:");

        lblTotalChapa.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblTotalChapa.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalChapa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblTotalMecanica.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblTotalMecanica.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalMecanica.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblTotalGeneral.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblTotalGeneral.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalGeneral.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel4)
                        .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(lblTotalMecanica, javax.swing.GroupLayout.DEFAULT_SIZE, 132, Short.MAX_VALUE)
                            .addComponent(lblTotalChapa, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(lblTotalGeneral, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblTotalChapa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTotalMecanica, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(lblTotalGeneral, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(15, 15, 15));

        cboVehiculo.setBackground(new java.awt.Color(10, 10, 10));
        cboVehiculo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cboVehiculo.setForeground(new java.awt.Color(255, 255, 255));
        cboVehiculo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboVehiculoActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Vehiculos:");

        jLabel7.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(102, 102, 102));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Seleccione un vehiculo");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cboVehiculo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 55, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addContainerGap())
        );

        bntRecalcular.setBackground(new java.awt.Color(255, 255, 0));
        bntRecalcular.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        bntRecalcular.setForeground(new java.awt.Color(51, 51, 51));
        bntRecalcular.setText("Recalcular");
        bntRecalcular.setBorderPainted(false);
        bntRecalcular.setFocusPainted(false);
        bntRecalcular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bntRecalcularActionPerformed(evt);
            }
        });

        btnCompletar.setBackground(new java.awt.Color(0, 204, 102));
        btnCompletar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCompletar.setForeground(new java.awt.Color(51, 51, 51));
        btnCompletar.setText("Completar");
        btnCompletar.setBorderPainted(false);
        btnCompletar.setFocusPainted(false);
        btnCompletar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompletarActionPerformed(evt);
            }
        });

        btnExportar.setBackground(new java.awt.Color(102, 102, 255));
        btnExportar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnExportar.setForeground(new java.awt.Color(240, 240, 240));
        btnExportar.setText("Exportar");
        btnExportar.setBorderPainted(false);
        btnExportar.setFocusPainted(false);
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });

        lblEstado.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(255, 255, 255));
        lblEstado.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        jScrollPane1.setBackground(new java.awt.Color(51, 51, 51));
        jScrollPane1.setAutoscrolls(true);

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblDetalle);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(199, 199, 199)
                        .addComponent(lblEstado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(bntRecalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnCompletar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(bntRecalcular)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCompletar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExportar))
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 620, 340));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bntRecalcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bntRecalcularActionPerformed
        // TODO add your handling code here:
        refrescar();
    }//GEN-LAST:event_bntRecalcularActionPerformed

    private void btnCompletarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompletarActionPerformed
        // TODO add your handling code here:
         String dom = domSel();
        if (dom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un vehiculo");
            return;
        }
        if(JOptionPane.showConfirmDialog(this, "desea marcar COMPLETO el presupuesto de " +dom + "?"
                , "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){
            try{
                java.math.BigDecimal tCh = dao.totalChapa(dom);
                java.math.BigDecimal tMe = dao.totalMecanica(dom);
                dao.actualizarTotales(dom,tCh, tMe);
                dao.marcarCompleto(dom);
                refrescar();
                JOptionPane.showMessageDialog(this, "Presupuesto marcado como COMPLETO");
            }catch (Exception ex){
                JOptionPane.showMessageDialog(this,ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }      
    }//GEN-LAST:event_btnCompletarActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        // TODO add your handling code here:
        exportarCSV();
    }//GEN-LAST:event_btnExportarActionPerformed

    private void cboVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboVehiculoActionPerformed
        // TODO add your handling code here:
        if(cargando) return;
        refrescar();
    }//GEN-LAST:event_cboVehiculoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PresupuestosView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PresupuestosView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PresupuestosView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PresupuestosView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PresupuestosView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bntRecalcular;
    private javax.swing.JButton btnCompletar;
    private javax.swing.JButton btnExportar;
    private javax.swing.JComboBox<String> cboVehiculo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblTotalChapa;
    private javax.swing.JLabel lblTotalGeneral;
    private javax.swing.JLabel lblTotalMecanica;
    private javax.swing.JTable tblDetalle;
    // End of variables declaration//GEN-END:variables
}
