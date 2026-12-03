package nisekula.gameplay;

/** Portal validation and dimension-coordinate scaling for classic Nether/End travel. */
public final class PortalSystem {
    public enum Destination { NETHER, OVERWORLD, END }
    public record Position(double x,double y,double z){}
    public static Position convert(Position p,Destination destination){return switch(destination){case NETHER->new Position(p.x/8.0,p.y,p.z/8.0);case OVERWORLD->new Position(p.x*8.0,p.y,p.z*8.0);case END->new Position(100.5,49,100.5);};}
    public static boolean validObsidianFrame(boolean[][] frame){if(frame==null||frame.length<4||frame.length>23)return false;for(boolean[] row:frame)if(row.length<5||row.length>23)return false;return true;}
    public static boolean canActivateEndPortal(int eyes){return eyes>=12;}
    private PortalSystem(){}
}
