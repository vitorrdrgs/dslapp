
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.dslapp;

import com.dslapp.repository.MemoryRepository;
import com.dslapp.service.DslService;
import com.dslapp.scripts.ScriptService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Dslapp {
    public static void main(String[] args) throws Exception {
        String code = null;
        String op = null;
        String scriptName = null;
        String content = null;
        java.nio.file.Path scriptsDir = java.nio.file.Path.of("scripts");
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {

                case "--scripts-dir":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing argument to --scripts-dir");
                        System.exit(1);
                    }
                    scriptsDir = Path.of(args[++i]);
                    break;
                case "--script-create":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing script name for --script-create");
                        System.exit(1);
                    }
                    op = "create";
                    scriptName = args[++i];
                    break;
                case "--script-edit":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing script name for --script-edit");
                        System.exit(1);
                    }
                    op = "edit";
                    scriptName = args[++i];
                    break;
                case "--script-view":
                    op = "view";
                    if (i + 1 < args.length && !args[i+1].startsWith("--")) {
                        scriptName = args[++i];
                    }
                    break;
                case "--content":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing argument to --content");
                        System.exit(1);
                    }
                    content = args[++i];
                    break;
                case "--from-file":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing argument to --from-file");
                        System.exit(1);
                    }
                    try {
                        content = Files.readString(Path.of(args[++i]));
                    } catch (Exception e) {
                        System.err.println("Failed to read content from file: " + e.getMessage());
                        System.exit(1);
                    }
                    break;
                case "--eval":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing argument to --eval");
                        System.exit(1);
                    }
                    code = args[++i];
                    break;
                case "--file":
                    if (i + 1 >= args.length) {
                        System.err.println("Missing argument to --file");
                        System.exit(1);
                    }
                    code = Files.readString(Path.of(args[++i]));
                    break;
            }
        }
        if (code == null && op == null) {
            System.out.println("Usage:");
            System.out.println("  Execute: java -jar dslapp.jar --eval \"number x=2; print x;\" | --file path.dsl");
            System.out.println("  Scripts:");
            System.out.println("    --script-create <name> [--content <text> | --from-file <path>] [--scripts-dir <dir>]");
            System.out.println("    --script-edit   <name> [--content <text> | --from-file <path>] [--scripts-dir <dir>]");
            System.out.println("    --script-view   [<name>] [--scripts-dir <dir>]    (no name -> list)");
            return;
        }

        if (op != null) {
            ScriptService ss = new ScriptService(scriptsDir);
            try {
                switch (op) {
                    case "create": {
                        if (content == null) content = "";
                        var file = ss.createScript(scriptName, content);
                        System.out.println("{\"status\":\"created\",\"file\":\"" + file.toString().replace("\\", "\\\\") + "\"}");
                        return;
                    }
                    case "edit": {
                        if (content == null) content = "";
                        var file = ss.editScript(scriptName, content);
                        System.out.println("{\"status\":\"updated\",\"file\":\"" + file.toString().replace("\\", "\\\\") + "\"}");
                        return;
                    }
                    case "view": {
                        if (scriptName == null) {
                            var list = ss.listScripts();
                            StringBuilder sb = new StringBuilder();
                            sb.append('{').append("\"scripts\":[");
                            boolean first = true;
                            for (var s : list) {
                                if (!first) sb.append(',');
                                first = false;
                                sb.append('"').append(s.replace("\"","\\\"")).append('"');
                            }
                            sb.append("]}");
                            System.out.println(sb.toString());
                            return;
                        } else {
                            var text = ss.readScript(scriptName);
                            System.out.println(text);
                            return;
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Script operation failed: " + e.getMessage());
                System.exit(1);
            }
        }
        

        MemoryRepository repo = new MemoryRepository();
        com.dslapp.service.DslService service = new DslService(repo);
        Map<String, Object> result = service.execute(code);

        System.out.println(toJson(result));
    }

    private static String toJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(escape(e.getKey())).append('"').append(':');
            sb.append(valueToJson(e.getValue()));
        }
        sb.append('}');
        return sb.toString();
    }

    private static String valueToJson(Object v) {
        if (v == null) return "null";
        if (v instanceof String s) return '"' + escape(s) + '"';
        if (v instanceof Number n) return String.valueOf(n);
        if (v instanceof Boolean b) return b ? "true" : "false";
        if (v instanceof java.util.Map<?,?> m) {
            StringBuilder sb = new StringBuilder();
            sb.append('{');
            boolean first = true;
            for (var entry : m.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append('"').append(escape(String.valueOf(entry.getKey()))).append('"').append(':');
                sb.append(valueToJson(entry.getValue()));
            }
            sb.append('}');
            return sb.toString();
        }
        if (v instanceof java.util.List<?> list) {
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            boolean first = true;
            for (var item : list) {
                if (!first) sb.append(',');
                first = false;
                sb.append(valueToJson(item));
            }
            sb.append(']');
            return sb.toString();
        }
        return '"' + escape(String.valueOf(v)) + '"';
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
