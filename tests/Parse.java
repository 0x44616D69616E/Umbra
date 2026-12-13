import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
public final class Parse {
    public static void main(String[] args)throws Exception{
        JavaCompiler c=ToolProvider.getSystemJavaCompiler();DiagnosticCollector<JavaFileObject> d=new DiagnosticCollector<>();try(StandardJavaFileManager f=c.getStandardFileManager(d,null,null)){JavacTask t=(JavacTask)c.getTask(null,f,d,List.of("-proc:none"),null,f.getJavaFileObjectsFromStrings(Arrays.asList(args)));t.parse();boolean error=false;for(var x:d.getDiagnostics()){if(x.getKind()==Diagnostic.Kind.ERROR){System.err.println(x);error=true;}}if(error)throw new AssertionError("Java syntax invalid");}System.out.println("Java syntax parsed: "+args.length+" files");
    }
}
