package app;

import controlador.PrincipalController;
import factory.AdministradorFactory;
import factory.MedicoFactory;
import factory.PacienteFactory;
import modelo.Medico;
import repositorio.ClinicaRepositorio;
import vista.ConsolaVista;

public class Main {
    public static void main(String[] args) {
        cargarDatosIniciales();
        new PrincipalController(new ConsolaVista()).iniciar();
    }

    private static void cargarDatosIniciales() {
        ClinicaRepositorio repo = ClinicaRepositorio.getInstancia();

        Medico m1 = new MedicoFactory().crear("Carlos Rojas", "40022334", "carlos@hospital.com", "912345678", "Cardiologia");
        m1.definirDisponibilidad("Lunes 09:00 - 12:00");
        Medico m2 = new MedicoFactory().crear("Maria Quispe", "40055667", "maria@hospital.com", "923456789", "Pediatria");
        m2.definirDisponibilidad("Martes 14:00 - 18:00");
        repo.agregarMedico(m1);
        repo.agregarMedico(m2);

        repo.agregarPersonal(new AdministradorFactory().crear("Lucia Paredes", "50033445", "lucia@hospital.com", "955555555", "TOTAL"));
        repo.agregarPaciente(new PacienteFactory().crear("Ana Torres", "70011223", "ana@correo.com", "987654321", "Rimac Salud"));
    }
}