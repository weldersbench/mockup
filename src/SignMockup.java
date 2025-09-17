import javax.swing.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class SignMockup {

    public static void main(String[] args) {

        String caminhoBat = "C:\\Mockup\\MockupFileCreationToolQA.bat";
        String caminhoSerial = "C:\\Mockup\\serial_islero.txt";

        String serialNovo = JOptionPane.showInputDialog("Digite Serial_Islero: ");
        String comPort = JOptionPane.showInputDialog("Digite a COM: ");
        String mfctDateNovo = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));


        try {
            atualizaDate(caminhoBat, "set MFCT_DATE=", mfctDateNovo);
            atualizaCom(caminhoBat, "set MFCT_SIGNKIT_COMPORT=", comPort);
            atualizaTXT(caminhoSerial, serialNovo);

            executaBat(caminhoBat);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Atualiza o valor no .bat (linha específica que contém "set MFCT_DATE="),
    public static void atualizaDate(String caminho, String chave, String novoValor) throws IOException{

        List<String> linhaBat = Files.readAllLines(Paths.get(caminho));
        List<String> linhaAtualizada = linhaBat.stream()
                .map(linha -> linha.startsWith(chave) ? chave + novoValor : linha)
                .collect(Collectors.toList());

        Files.write(Paths.get(caminho), linhaAtualizada, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("Arquivo BAT atualizado! " + caminho);

    }

    public static void atualizaCom(String caminho, String chave, String novoValor) throws IOException {

        List<String> linhaCom = Files.readAllLines(Paths.get(caminho));
        List<String> linhaComAtualizada = linhaCom.stream()
                .map(linha -> linha.startsWith(chave) ? chave + novoValor : linha)
                .toList();

        Files.write(Paths.get(caminho), linhaComAtualizada, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("Arquivo BAT atualizado! " + caminho);
    }

    // Substitui o conteudo do arquivo pelo o novo.
    public static void atualizaTXT(String caminho, String novoValor) throws IOException{
        List<String> linhas = Files.readAllLines(Paths.get(caminho));

        if (linhas.isEmpty()){
            throw new IOException("Arquivo está vazio: " + caminho);
        }

        String serialAntigo = linhas.get(0);
        String serialNovo = serialAntigo.replace(serialAntigo, novoValor);

        Files.write(Paths.get(caminho), serialNovo.getBytes(), StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("Arquivo serial atualizado! " + caminho);

    }

    // Executa o arquivo BAT
    public static void executaBat(String caminho) throws IOException, InterruptedException {

        File arquivoBat = new File(caminho);

        if(!arquivoBat.exists()){
            System.out.println("Erro: Arquivo BAT não encontrado. " + caminho);

            return;
        }

        ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", "\"" + caminho + "\"");

        builder.directory(arquivoBat.getParentFile());

        builder.redirectErrorStream(true);
        Process process = builder.start();

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
            Thread.sleep(1000); // Dá um tempo para o bat iniciar
            writer.write("\n"); // Simula ENTER
            writer.flush();
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))){
            String linha;
            while ((linha = reader.readLine()) != null){
                System.out.println(linha);
            }

            int exitCode = process.waitFor();
            System.out.println("Processo Finalizado: " + caminho + exitCode);

        }
    }
}
