package app;

import factory.AdministradorFactory;
import factory.MedicoFactory;
import factory.PacienteFactory;
import modelo.Medico;
import repositorio.ClinicaRepositorio;

public class DatosIniciales {
    public static void cargar() {
        ClinicaRepositorio repo = ClinicaRepositorio.getInstancia();

        Medico m1 = new MedicoFactory().crear("Carlos Rojas", "40022334", "carlos@hospital.com", "912345678", "Cardiologia");
        m1.definirDisponibilidad("Lunes 09:00 - 12:00");
        Medico m2 = new MedicoFactory().crear("Maria Quispe", "40055667", "maria@hospital.com", "923456789", "Pediatria");
        m2.definirDisponibilidad("Martes 14:00 - 18:00");

        // ---- Medicos nuevos ----
        Medico m3 = new MedicoFactory().crear("Lucia Fernandez", "40123456", "lucia.f@hospital.com", "934567890", "Dermatologia");
        m3.definirDisponibilidad("Miercoles 08:00 - 13:00");
        Medico m4 = new MedicoFactory().crear("Jorge Salazar", "41234567", "jorge@hospital.com", "945678901", "Traumatologia");
        m4.definirDisponibilidad("Jueves 10:00 - 16:00");
        Medico m5 = new MedicoFactory().crear("Rosa Mendoza", "42345678", "rosa@hospital.com", "956789012", "Ginecologia");
        m5.definirDisponibilidad("Viernes 09:00 - 14:00");
        Medico m6 = new MedicoFactory().crear("Pedro Vargas", "43456789", "pedro@hospital.com", "967890123", "Medicina General");
        m6.definirDisponibilidad("Lunes 14:00 - 18:00");

        repo.agregarMedico(m1);
        repo.agregarMedico(m2);
        repo.agregarMedico(m3);
        repo.agregarMedico(m4);
        repo.agregarMedico(m5);
        repo.agregarMedico(m6);

        repo.agregarPersonal(new AdministradorFactory().crear("Lucia Paredes", "50033445", "lucia@hospital.com", "955555555", "TOTAL"));
        repo.agregarPaciente(new PacienteFactory().crear("Ana Torres", "70011223", "ana@correo.com", "987654321", "Rimac Salud"));
    }
}