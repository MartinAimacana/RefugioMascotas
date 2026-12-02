import negocio.*; import modelo.*; import excepciones.*; import estructuras.*; import java.util.*;
public class Verificacion {
 static int ok=0; static void check(String id, boolean b, String msg){if(!b)throw new AssertionError(id+": "+msg); System.out.println(id+" | SI | "+msg);ok++;}
 public static void main(String[] args) throws Exception {
  Sistema s=new Sistema(); DatosIniciales.cargar(s); GestorUsuarios u=new GestorUsuarios(s); GestorPerros g=new GestorPerros(s); GestorPostulantes gp=new GestorPostulantes(s,u); GestorEvaluaciones e=new GestorEvaluaciones(s,gp); GestorSolicitudes sol=new GestorSolicitudes(s); Evaluador ev=(Evaluador)u.buscarUsuarioPorLogin("evaluador");
  check("VF01",g.totalPerros()==6 && s.getPostulantes().size()==5,"Carga: 6 perros y 5 postulantes");
  Perro p=g.crearCaso("Milo",2,"años","Mediano","Delicada","Tratamiento","Tranquila","Media",true,true);
  check("VF02",p.getEstadoCaso().equals("En recuperacion"),"Milo: En recuperacion");
  try {g.crearCaso("Error",0,"años","Mediano","Buena","","Tranquila","Media",true,true);throw new AssertionError();}catch(ValidacionException ex){check("VF03",true,ex.getMessage());}
  g.actualizarSalud(p.getCodigo(),"Buena","",u.buscarUsuarioPorLogin("veterinario"));
  check("VF04",p.getEstadoCaso().equals("Listo para evaluacion")&&g.contarControlesRecursivo(p.getCodigo())==1,"Milo: Listo para evaluacion; 1 control");
  try{g.buscarPorCodigo(999);throw new AssertionError();}catch(EntidadNoEncontradaException ex){check("VF05",true,ex.getMessage());}
  Perro nala=g.buscarPorCodigo(2);Postulante maria=(Postulante)u.buscarUsuarioPorLogin("maria"); Evaluacion eval=e.evaluarCompatibilidad(nala,maria,ev);
  check("VF06",eval.getPuntaje()==100&&eval.getDecision().equals("Pendiente"),"Nala / Maria: 100/100; Pendiente");
  try{e.evaluarCompatibilidad(nala,maria,ev);throw new AssertionError();}catch(OperacionInvalidaException ex){check("VF07",true,ex.getMessage());}
  Postulante andrea=(Postulante)u.buscarUsuarioPorLogin("andrea"); Perro bajo=g.crearCaso("Rex",3,"años","Grande","Buena","","Tranquila","Alta",false,false); sol.registrarSolicitud(andrea,bajo,Solicitud.Preferencia.SECUNDARIA); Evaluacion low=e.evaluarCompatibilidad(bajo,andrea,ev);
  check("VF08",low.getPuntaje()==35,"Rex / Andrea: "+low.getPuntaje()+"/100");
  try{e.registrarDecision(low.getCodigo(),"Aprobado","",ev);throw new AssertionError();}catch(ValidacionException ex){check("VF09",true,ex.getMessage());}
  e.registrarDecision(eval.getCodigo(),"Aprobado","",ev); check("VF10",nala.isRetirado()&&eval.getDecision().equals("Aprobado"),"Nala: Aprobado; retirada del proceso");
  List<Evaluacion> list=e.listarOrdenadasPorPuntajeDesc(); boolean sorted=true;for(int i=1;i<list.size();i++)sorted &=list.get(i-1).getPuntaje()>=list.get(i).getPuntaje();check("VF11",sorted,"Quicksort: puntajes descendentes");
  try{g.eliminarPerro(bajo.getCodigo());throw new AssertionError();}catch(OperacionInvalidaException ex){check("VF12",true,ex.getMessage());}
  check("VF13",sol.registrarSolicitud(andrea,bajo,Solicitud.Preferencia.SECUNDARIA).getPreferencia()==Solicitud.Preferencia.SECUNDARIA,"Solicitud repetida conserva preferencia");
  Perro luna=g.buscarPorCodigo(6);sol.registrarSolicitud(maria,luna,Solicitud.Preferencia.SECUNDARIA); Evaluacion stale=e.evaluarCompatibilidad(luna,maria,ev);g.actualizarSalud(luna.getCodigo(),"Regular","Control",u.buscarUsuarioPorLogin("veterinario"));
  try{e.registrarDecision(stale.getCodigo(),"Aprobado","",ev);throw new AssertionError();}catch(ValidacionException ex){check("VF14",true,ex.getMessage());}

  System.out.println("TOTAL: "+ok+" casos aprobados");
 }
}
