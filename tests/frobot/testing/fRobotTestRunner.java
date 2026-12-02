package frobot.testing;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import static frobot.testing.TestSupport.*;

/** Independent test groups; each group fails if any explicit assertion fails. */
public final class fRobotTestRunner {
    private fRobotTestRunner() {}
    private static String csv(String x){return "\""+x.replace("\"","\"\"")+"\"";}
    public static void main(String[] args) throws Exception {
        String mode=args.length>0?args[0]:"all";
        if(!Set.of("all","component","integration").contains(mode))throw new IllegalArgumentException("Use all, component or integration");
        var cases=new ArrayList<Case>();if(!mode.equals("integration"))cases.addAll(ComponentTests.cases());if(!mode.equals("component"))cases.addAll(IntegrationTests.cases());
        var rows=new ArrayList<String>();rows.add("Test ID,Trace references,Target operation,Input,Expected result,Actual result,Status");
        int passed=0;
        System.out.println("Fullerton_Robot | T01 | C02 v0.2 | "+mode.toUpperCase(Locale.ROOT));
        System.out.println("Java "+System.getProperty("java.version")+" | simulation only | explicit assertions");
        for(var c:cases){String actual,status;try{c.check().run();actual=c.expected()+" (all explicit assertions matched)";status="PASS";passed++;}catch(AssertionError|Exception ex){actual=ex.getClass().getSimpleName()+": "+Objects.toString(ex.getMessage(),"no message");status="FAIL";}
            System.out.printf("%-5s %-4s %s%n",c.id(),status,c.expected());if(status.equals("FAIL"))System.out.println("      "+actual);
            rows.add(String.join(",",List.of(c.id(),c.ref(),c.target(),c.input(),c.expected(),actual,status).stream().map(fRobotTestRunner::csv).toList()));}
        System.out.printf("RESULT: %d/%d groups passed; %d failed%n",passed,cases.size(),cases.size()-passed);
        if(args.length>1)Files.write(Path.of(args[1]),rows,StandardCharsets.UTF_8);
        if(passed!=cases.size())System.exit(1);
    }
}
