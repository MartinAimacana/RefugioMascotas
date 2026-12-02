package negocio;

import modelo.*;
import java.time.LocalDate;

public class DatosIniciales {

    public static void cargar(Sistema sistema) {
        try {
            GestorUsuarios usuarios = new GestorUsuarios(sistema);

            usuarios.registrarAdministrador("admin", "clave123*");
            usuarios.registrarEvaluador("evaluador", "clave123*");
            usuarios.registrarVeterinario("veterinario", "clave123*", "Medicina general");
            usuarios.registrarEspecialistaConducta("conducta", "clave123*");

            GestorPerros perros = new GestorPerros(sistema);

            perros.crearCaso("Max", 3, "años", "Mediano", "Buena", "",
                    "Tranquila", "Media", true, true);

            perros.crearCaso("Nala", 2, "años", "Mediano", "Buena", "",
                    "Tranquila", "Alta", true, true);

            perros.crearCaso("Rocky", 5, "años", "Grande", "Buena", "",
                    "Tranquila", "Alta", false, false);

            perros.crearCaso("Toby", 1, "años", "Pequeño", "Buena", "",
                    "Tranquila", "Baja", true, true);

            perros.crearCaso("Bruno", 7, "años", "Grande", "Buena",
                    "", "Tranquila", "Baja", false, true);

            perros.crearCaso("Luna", 2, "años", "Mediano", "Buena", "",
                    "Tranquila", "Media", true, true);

            GestorPostulantes postulantes = new GestorPostulantes(sistema, usuarios);

            postulantes.registrarPostulante("1710034065", "Luis Garcia",
                    "Casa", "Medio", "Media", false, true,
                    "Desea un perro de tamaño mediano para que le haga compañía.", "luis", "clave123*");

            postulantes.registrarPostulante("0910034065", "Maria Lopez",
                    "Departamento", "Alto", "Alta", true, false,
                    "Busca una mascota activa para jugar con sus hijos.", "maria", "clave123*");

            postulantes.registrarPostulante("1810034064", "Juan Castro",
                    "Finca", "Alto", "Ninguna", false, true,
                    "Quiere un perro grande para cuidar los linderos.", "juan", "clave123*");

            postulantes.registrarPostulante("1010034062", "Andrea Mendoza",
                    "Casa", "Bajo", "Media", true, true,
                    "Busca un perro tranquilo que conviva con sus niños.", "andrea", "clave123*");

            postulantes.registrarPostulante("0510034069", "Carlos Palacios",
                    "Departamento", "Medio", "Ninguna", false, false,
                    "Desea un perrito faldero de compañía.", "carlosp", "clave123*");

            for (modelo.Usuario u : sistema.getUsuarios()) {
                u.setPreguntaSeguridad("nombre del perro");
                u.setRespuestaSeguridad("lucky");
            }
            for (modelo.Postulante p : sistema.getPostulantes()) {
                p.setPreguntaSeguridad("nombre del perro");
                p.setRespuestaSeguridad("lucky");
            }

            GestorSolicitudes solicitudes = new GestorSolicitudes(sistema);

            Postulante pLuis = (Postulante) usuarios.buscarUsuarioPorLogin("luis");
            Postulante pMaria = (Postulante) usuarios.buscarUsuarioPorLogin("maria");
            Postulante pJuan = (Postulante) usuarios.buscarUsuarioPorLogin("juan");
            Postulante pAndrea = (Postulante) usuarios.buscarUsuarioPorLogin("andrea");
            Postulante pCarlos = (Postulante) usuarios.buscarUsuarioPorLogin("carlosp");

            Perro pMax = perros.buscarPorCodigo(1);
            Perro pNala = perros.buscarPorCodigo(2);
            Perro pRocky = perros.buscarPorCodigo(3);
            Perro pToby = perros.buscarPorCodigo(4);
            Perro pBruno = perros.buscarPorCodigo(5);

            solicitudes.registrarSolicitud(pLuis, pMax, modelo.Solicitud.Preferencia.PRINCIPAL);
            solicitudes.registrarSolicitud(pMaria, pNala, modelo.Solicitud.Preferencia.PRINCIPAL);
            solicitudes.registrarSolicitud(pJuan, pRocky, modelo.Solicitud.Preferencia.PRINCIPAL);
            solicitudes.registrarSolicitud(pAndrea, pToby, modelo.Solicitud.Preferencia.PRINCIPAL);
            solicitudes.registrarSolicitud(pCarlos, pBruno, modelo.Solicitud.Preferencia.PRINCIPAL);

            pToby.setConducta("Nerviosa");
            pBruno.setSalud("Regular");
            pBruno.setDetallesSalud("Control por edad avanzada");

            Evaluador evalObj = (Evaluador) usuarios.buscarUsuarioPorLogin("evaluador");

            LocalDate decisionMockDate = LocalDate.now().minusDays(120);
            Evaluacion evMax = new Evaluacion(sistema.generarCodigoEvaluacion(), pMax, pLuis, evalObj, 95, "Alta compatibilidad", "Excelente hogar.");
            evMax.aplicarDecision("Aprobado", "Aprobado por el comité");
            
            try {
                java.lang.reflect.Field fieldFechaDecision = Evaluacion.class.getDeclaredField("fechaDecision");
                fieldFechaDecision.setAccessible(true);
                fieldFechaDecision.set(evMax, decisionMockDate);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            
            sistema.getEvaluaciones().add(evMax);
            pMax.registrarEvaluacion(evMax);
            pLuis.registrarEvaluacion(evMax);
            evalObj.registrarEvaluacionRealizada(evMax);
            evalObj.sumarDecisionRegistrada();
            
            pMax.retirarDelProceso();
            
            Evaluacion evRocky = new Evaluacion(sistema.generarCodigoEvaluacion(), pRocky, pJuan, evalObj, 60, "Compatibilidad baja", "No apto para espacio reducido.");
            evRocky.aplicarDecision("Rechazado", "Espacio no cumple requisitos mínimos.");
            sistema.getEvaluaciones().add(evRocky);
            pRocky.registrarEvaluacion(evRocky);
            pJuan.registrarEvaluacion(evRocky);
            evalObj.registrarEvaluacionRealizada(evRocky);
            evalObj.sumarDecisionRegistrada();

            Evaluacion evToby = new Evaluacion(sistema.generarCodigoEvaluacion(), pToby, pAndrea, evalObj, 75, "Compatibilidad aceptable", "Requiere validar espacio físico en el domicilio.");
            evToby.aplicarDecision("Requiere visita domiciliaria", "Confirmar si el patio trasero tiene cerca segura.");
            sistema.getEvaluaciones().add(evToby);
            pToby.registrarEvaluacion(evToby);
            pAndrea.registrarEvaluacion(evToby);
            evalObj.registrarEvaluacionRealizada(evToby);
            evalObj.sumarDecisionRegistrada();

            Evaluacion evBruno = new Evaluacion(sistema.generarCodigoEvaluacion(), pBruno, pCarlos, evalObj, 85, "Buena compatibilidad", "Requiere entrevista presencial con el núcleo familiar.");
            evBruno.aplicarDecision("Requiere entrevista", "Conversar sobre los cuidados específicos de un perro senior.");
            sistema.getEvaluaciones().add(evBruno);
            pBruno.registrarEvaluacion(evBruno);
            pCarlos.registrarEvaluacion(evBruno);
            evalObj.registrarEvaluacionRealizada(evBruno);
            evalObj.sumarDecisionRegistrada();

        } catch (Exception e) {
            System.out.println("No se pudieron cargar los datos iniciales: " + e.getMessage());
        }
    }
}
