import dao.EmpleadoDAO;
import entidades.Departamento;
import entidades.Empleado;
import util.HibernateUtil;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Main extends JFrame {

    private final EmpleadoDAO dao;

    public Main() {
        this.dao = new EmpleadoDAO("hibernate.cfg.xml");

        setTitle("Práctica CRUD con Hibernate (Swing)");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Crear", panelCrear());
        tabs.addTab("Buscar", panelBuscar());
        tabs.addTab("Modificar", panelModificar());
        tabs.addTab("Borrar", panelBorrar());

        add(tabs, BorderLayout.CENTER);

        // Cierra la SessionFactory al salir (solo si tu DAO NO la cierra en cada método)
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                try { HibernateUtil.closeSessionFactory(); } catch (Exception ignored) {}
            }
        });
    }

    // -------------------- CREATE --------------------
    private JPanel panelCrear() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        JTextField tfNombre = new JTextField();
        JTextField tfApellido = new JTextField();
        JTextField tfOficio = new JTextField();
        JTextField tfSalario = new JTextField();
        JTextField tfDeptNo = new JTextField();

        form.add(new JLabel("Nombre:"));
        form.add(tfNombre);
        form.add(new JLabel("Apellido:"));
        form.add(tfApellido);
        form.add(new JLabel("Oficio:"));
        form.add(tfOficio);
        form.add(new JLabel("Salario:"));
        form.add(tfSalario);
        form.add(new JLabel("Dept No (existente):"));
        form.add(tfDeptNo);

        JTextArea feedback = new JTextArea(6, 20);
        feedback.setEditable(false);

        JButton btnCrear = new JButton("Crear empleado");

        btnCrear.addActionListener(e -> {
            String nombre = tfNombre.getText().trim();
            String apellido = tfApellido.getText().trim();
            String oficio = tfOficio.getText().trim();

            if (nombre.isEmpty() || apellido.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nombre y Apellido son obligatorios.");
                return;
            }

            BigDecimal salario;
            int deptNo;

            try {
                salario = new BigDecimal(tfSalario.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Salario inválido. Ejemplo: 1200.50");
                return;
            }

            try {
                deptNo = Integer.parseInt(tfDeptNo.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "DeptNo inválido (tiene que ser un número).");
                return;
            }

            btnCrear.setEnabled(false);
            feedback.setText("Procesando...\n");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    Departamento dep = dao.buscarDepartamentoPorId(deptNo);
                    if (dep == null) {
                        return "No existe departamento con id " + deptNo;
                    }

                    Empleado emp = new Empleado(nombre, apellido, oficio, LocalDate.now(), salario, dep);
                    dao.insertarEmpleado(emp);
                    return "Empleado insertado correctamente. Departamento: " + dep.getDeptNo();
                }

                @Override
                protected void done() {
                    try {
                        String msg = get();
                        feedback.append(msg);

                        if (msg.startsWith("Empleado insertado correctamente")) {
                            tfNombre.setText("");
                            tfApellido.setText("");
                            tfOficio.setText("");
                            tfSalario.setText("");
                            tfDeptNo.setText("");
                        }
                    } catch (Exception ex) {
                        feedback.append("Error: " + ex.getMessage());
                    } finally {
                        btnCrear.setEnabled(true);
                    }
                }
            }.execute();
        });

        JPanel south = new JPanel(new BorderLayout(10, 10));
        south.add(btnCrear, BorderLayout.NORTH);
        south.add(new JScrollPane(feedback), BorderLayout.CENTER);

        p.add(form, BorderLayout.NORTH);
        p.add(south, BorderLayout.CENTER);
        return p;
    }

    // -------------------- READ --------------------
    private JPanel panelBuscar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tfId = new JTextField(10);
        JButton btnBuscar = new JButton("Buscar");
        top.add(new JLabel("ID (emp_no):"));
        top.add(tfId);
        top.add(btnBuscar);

        JTextArea out = new JTextArea();
        out.setEditable(false);

        btnBuscar.addActionListener(e -> {
            int id;
            try {
                id = Integer.parseInt(tfId.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "ID inválido (tiene que ser un número).");
                return;
            }

            btnBuscar.setEnabled(false);
            out.setText("Buscando...\n");

            new SwingWorker<Empleado, Void>() {
                @Override
                protected Empleado doInBackground() {
                    return dao.buscarPorId(id);
                }

                @Override
                protected void done() {
                    try {
                        Empleado emp = get();
                        if (emp == null) {
                            out.setText("No existe empleado con id " + id);
                        } else {
                            out.setText(
                                    "Empleado encontrado\n" +
                                            "ID: " + emp.getEmpNo() + "\n" +
                                            "Nombre: " + emp.getNombre() + "\n" +
                                            "Apellido: " + emp.getApellido() + "\n" +
                                            "Oficio: " + emp.getOficio() + "\n" +
                                            "Salario: " + emp.getSalario() + "\n" +
                                            "Departamento: " + (emp.getDepartamento() != null
                                            ? emp.getDepartamento().getDeptNo() + " - " + emp.getDepartamento().getDnombre()
                                            : "SIN DEP")
                            );
                        }
                    } catch (Exception ex) {
                        out.setText("Error: " + ex.getMessage());
                    } finally {
                        btnBuscar.setEnabled(true);
                    }
                }
            }.execute();
        });

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(out), BorderLayout.CENTER);
        return p;
    }

    // -------------------- UPDATE --------------------
    private JPanel panelModificar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tfId = new JTextField(10);
        JButton btnCargar = new JButton("Cargar");
        top.add(new JLabel("ID (emp_no):"));
        top.add(tfId);
        top.add(btnCargar);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        JTextField tfNombre = new JTextField();
        JTextField tfApellido = new JTextField();
        JTextField tfOficio = new JTextField();
        JTextField tfSalario = new JTextField();
        JTextField tfDeptNo = new JTextField();

        form.add(new JLabel("Nombre:"));
        form.add(tfNombre);
        form.add(new JLabel("Apellido:"));
        form.add(tfApellido);
        form.add(new JLabel("Oficio:"));
        form.add(tfOficio);
        form.add(new JLabel("Salario:"));
        form.add(tfSalario);
        form.add(new JLabel("Dept No:"));
        form.add(tfDeptNo);

        JButton btnGuardar = new JButton("Guardar cambios");
        btnGuardar.setEnabled(false);

        JLabel status = new JLabel(" ");

        final Empleado[] cargado = new Empleado[1];

        btnCargar.addActionListener(e -> {
            int id;
            try {
                id = Integer.parseInt(tfId.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "ID inválido (tiene que ser un número).");
                return;
            }

            btnCargar.setEnabled(false);
            status.setText("Cargando...");

            new SwingWorker<Empleado, Void>() {
                @Override
                protected Empleado doInBackground() {
                    return dao.buscarPorId(id);
                }

                @Override
                protected void done() {
                    try {
                        Empleado emp = get();
                        cargado[0] = emp;

                        if (emp == null) {
                            status.setText("No existe empleado con id " + id);
                            btnGuardar.setEnabled(false);
                            return;
                        }

                        tfNombre.setText(emp.getNombre());
                        tfApellido.setText(emp.getApellido());
                        tfOficio.setText(emp.getOficio());
                        tfSalario.setText(emp.getSalario() != null ? emp.getSalario().toString() : "");
                        tfDeptNo.setText(emp.getDepartamento() != null ? String.valueOf(emp.getDepartamento().getDeptNo()) : "");

                        status.setText("Empleado cargado. Edita y pulsa Guardar.");
                        btnGuardar.setEnabled(true);

                    } catch (Exception ex) {
                        status.setText("Error: " + ex.getMessage());
                        btnGuardar.setEnabled(false);
                    } finally {
                        btnCargar.setEnabled(true);
                    }
                }
            }.execute();
        });

        btnGuardar.addActionListener(e -> {
            if (cargado[0] == null) return;

            BigDecimal salario;
            int deptNo;

            try {
                salario = new BigDecimal(tfSalario.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Salario inválido.");
                return;
            }

            try {
                deptNo = Integer.parseInt(tfDeptNo.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "DeptNo inválido.");
                return;
            }

            String nombre = tfNombre.getText().trim();
            String apellido = tfApellido.getText().trim();
            String oficio = tfOficio.getText().trim();

            btnGuardar.setEnabled(false);
            status.setText("Guardando...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    Departamento dep = dao.buscarDepartamentoPorId(deptNo);
                    if (dep == null) {
                        return "No existe departamento " + deptNo;
                    }

                    Empleado emp = cargado[0];
                    emp.setNombre(nombre);
                    emp.setApellido(apellido);
                    emp.setOficio(oficio);
                    emp.setSalario(salario);
                    emp.setDepartamento(dep);

                    dao.actualizarEmpleado(emp);
                    return "Cambios guardados correctamente.";
                }

                @Override
                protected void done() {
                    try {
                        status.setText(get());
                    } catch (Exception ex) {
                        status.setText("Error: " + ex.getMessage());
                    } finally {
                        btnGuardar.setEnabled(true);
                    }
                }
            }.execute();
        });

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(form, BorderLayout.NORTH);
        center.add(btnGuardar, BorderLayout.CENTER);
        center.add(status, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // -------------------- DELETE --------------------
    private JPanel panelBorrar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tfId = new JTextField(10);
        JButton btnBorrar = new JButton("Borrar");
        top.add(new JLabel("ID (emp_no):"));
        top.add(tfId);
        top.add(btnBorrar);

        JTextArea out = new JTextArea(6, 20);
        out.setEditable(false);

        btnBorrar.addActionListener(e -> {
            int id;
            try {
                id = Integer.parseInt(tfId.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "ID inválido (tiene que ser un número).");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "¿Seguro que quieres borrar el empleado " + id + "?",
                    "Confirmar borrado",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            btnBorrar.setEnabled(false);
            out.setText("Borrando...\n");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    Empleado emp = dao.buscarPorId(id);
                    if (emp == null) {
                        return "No existe empleado con id " + id;
                    }

                    dao.borrarEmpleado(emp);
                    return "Empleado borrado correctamente.";
                }

                @Override
                protected void done() {
                    try {
                        out.setText(get());
                    } catch (Exception ex) {
                        out.setText("Error: " + ex.getMessage());
                    } finally {
                        btnBorrar.setEnabled(true);
                    }
                }
            }.execute();
        });

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(out), BorderLayout.CENTER);
        return p;
    }
}
