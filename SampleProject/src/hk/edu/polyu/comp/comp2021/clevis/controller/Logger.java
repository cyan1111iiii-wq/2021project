package hk.edu.polyu.comp.comp2021.clevis.controller;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class Logger {
    private BufferedWriter htmlWriter;
    private BufferedWriter txtWriter;
    private int commandIndex = 1;

    public Logger(String htmlFilePath, String txtFilePath) throws IOException {
        htmlWriter = new BufferedWriter(new FileWriter(htmlFilePath));
        txtWriter = new BufferedWriter(new FileWriter(txtFilePath));
        htmlWriter.write("<html><body><table border='1'>");
        htmlWriter.write("<tr><th>Index</th><th>Command</th></tr>");
    }

    public void log(String command) {
        try {
            txtWriter.write(command);
            txtWriter.newLine();

            htmlWriter.write("<tr><td>" + commandIndex + "</td><td>" + escapeHtml(command) + "</td></tr>");
            commandIndex++;
        } catch (IOException e) {
            System.err.println("Logging error: " + e.getMessage());
        }
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public void close() {
        try {
            htmlWriter.write("</table></body></html>");
            htmlWriter.close();
            txtWriter.close();
        } catch (IOException e) {
            System.err.println("Error closing log files: " + e.getMessage());
        }
    }
}
