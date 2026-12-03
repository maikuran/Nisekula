package nisekula.gameplay;

import java.util.Arrays;

/** Small tick-based redstone line with repeaters, torches and levers. */
public final class RedstoneCircuit {
    public enum Kind { WIRE, REPEATER, TORCH, LEVER, LAMP }
    public record Node(Kind kind,int delay){}
    private final Node[] nodes; private final int[] power; private final int[] pending;
    public RedstoneCircuit(Node... nodes){this.nodes=nodes.clone();power=new int[nodes.length];pending=new int[nodes.length];}
    public void setLever(int index,boolean on){if(nodes[index].kind()!=Kind.LEVER)throw new IllegalArgumentException("not a lever");power[index]=on?15:0;}
    public void tick(){int[] next=new int[power.length];for(int i=0;i<nodes.length;i++){Node n=nodes[i];if(n.kind()==Kind.LEVER)next[i]=power[i];else if(n.kind()==Kind.TORCH){boolean poweredNeighbor=(i>0&&power[i-1]>0)||(i+1<power.length&&power[i+1]>0);next[i]=poweredNeighbor?0:15;}else if(n.kind()==Kind.REPEATER){int source=i>0?power[i-1]:0;if(source>0){pending[i]=Math.max(1,n.delay());}else pending[i]=0;if(pending[i]>0){pending[i]--;if(pending[i]==0)next[i]=15;}}else if(n.kind()==Kind.WIRE){int source=Math.max(i>0?power[i-1]-1:0,i+1<power.length?power[i+1]-1:0);next[i]=Math.max(0,source);}}
        System.arraycopy(next,0,power,0,power.length);}
    public int power(int index){return power[index];} public boolean lit(int index){return nodes[index].kind()==Kind.LAMP&&((index>0&&power[index-1]>0)||(index+1<power.length&&power[index+1]>0));}
    public int[] snapshot(){return Arrays.copyOf(power,power.length);}
}
