package cl.duoc.tiotec.usuarios.model;

/**
 * Los 4 roles de TíoTec. Cada constante redefine descripcion() (polimorfismo)
 * y solo ADMIN responde true en esAdministrador().
 * Se guarda en MySQL como texto: "USUARIO", "TECNICO", "EDITOR" o "ADMIN".
 */
public enum Rol {

    USUARIO {
        @Override
        public String descripcion() {
            return "Se evalúa, sigue su plan de acciones y pide asistencia";
        }
    },
    TECNICO {
        @Override
        public String descripcion() {
            return "Atiende las solicitudes de asistencia y cambia su estado";
        }
    },
    EDITOR {
        @Override
        public String descripcion() {
            return "Crea, edita y elimina los consejos de la sección Aprende";
        }
    },
    ADMIN {
        @Override
        public String descripcion() {
            return "Tiene todos los permisos y gestiona los usuarios y sus roles";
        }

        @Override
        public boolean esAdministrador() {
            return true;
        }
    };

    public abstract String descripcion();

    public boolean esAdministrador() {
        return false;
    }
}
