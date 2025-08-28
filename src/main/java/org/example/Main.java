package org.example;

import org.example.dao.*;
import org.example.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class Main {

    static Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        inicio();
    }
    public static void inicio(){
        boolean sair = false;

        System.out.println("Sistema de Manutenção Industrial ");
        System.out.println("1 - Cadastrar Máquina ");
        System.out.println("2 - Cadastrar Técnico");
        System.out.println("3 - Cadastrar Peça");
        System.out.println("4 - Criar ordem de Manutenção");
        System.out.println("5 - Associar a Peça à Ordem");
        System.out.println("6 - Executar Manutenção");
        System.out.println("\n0 - sair");
        System.out.println("Selecione a operação desejada: ");

        int opcao = SC.nextInt();
        SC.nextLine();

        switch (opcao){
            case 1: {
                cadastrarMaquina();
                break;
            }
            case 2: {
                cadastrarTecnico();
                break;
            }
            case 3: {
                cadastrarPeca();
                break;
            }
            case 4: {
                criarOrdemManutencao();
                break;
            }
            case 5: {
                associarPecaOrdem();
                break;
            }
            case 6: {
                executarManutencao();
                break;
            }
            case 0: {
                sair = true;
                break;
            }
        }
        if(!sair){
            inicio();
        }
    }

    public static void cadastrarMaquina(){

        System.out.println("Digite o nome da Máquina: ");
        String nomeMaquina = SC.nextLine();

        System.out.println("Digite o setor da Máquina: ");
        String nomeSetor = SC.nextLine();

        // Validação para NOME e SETOR
        if (!nomeMaquina.isEmpty() && !nomeSetor.isEmpty()){

            Maquina maquina = new Maquina(nomeMaquina,nomeSetor, "OPERACIONAL");
            MaquinaDAO maquinaDAO = new MaquinaDAO();
            boolean maquinaExiste = maquinaDAO.bucasrMaquinaPorSetor(maquina);

            // Validação para ver se já EXISTE
            if (!maquinaExiste){
                maquinaDAO.inserirMaquina(maquina);
            }else{
                System.out.println("Máquina ja cadastrada no setor!");
            }
        }else{
            System.out.println("Nome máquina ou setor não informado!");
        }
    }

    public static void cadastrarTecnico(){

        System.out.println("Digite o nome do Técnico: ");
        String nometecnico = SC.nextLine();

        System.out.println("Digite a especialidade do Técnico: ");
        String especialidadeTecnico = SC.nextLine();

        // Validação para NOME e ESPECIALIDADE
        if (!nometecnico.isEmpty() && !especialidadeTecnico.isEmpty()){

            Tecnico tecnico = new Tecnico(nometecnico,especialidadeTecnico);
            TecnicoDAO tecnicoDAO = new TecnicoDAO();
            boolean tecnicoExiste = tecnicoDAO.bucasrTecnicoPorNome(nometecnico);

            // Validação para ver se já EXISTE
            if (!tecnicoExiste){
                tecnicoDAO.inserirTecnico(tecnico);
            }else{
                System.out.println("Técnico ja cadastrado no sistema!");
            }
        }else{
            System.out.println("Tecnico ou especialidade não informado!");
        }
    }

    public static void cadastrarPeca(){

        System.out.println("Digite o nome da Peça: ");
        String nomePeca = SC.nextLine();

        System.out.println("Digite a quantidade do estoque: ");
        double quantidadePeca = SC.nextDouble();
        SC.nextLine();

        // Validação para PEÇA e QUANTIDADE NO ESTOQUE
        if (!nomePeca.isEmpty() && quantidadePeca >= 0 ){

            Peca peca = new Peca(nomePeca,quantidadePeca);
            PecaDAO pecaDAO = new PecaDAO();
            boolean tecnicoExiste = pecaDAO.bucasrPecaPorNome(nomePeca);

            // Validação para ver se já EXISTE
            if (!tecnicoExiste){
                pecaDAO.inserirPeca(peca);
            }else{
                System.out.println("Peça ja cadastrada no estoque!");
            }
        }else{
            System.out.println("Peça ou estoque não informado!");
        }
    }

    public static void criarOrdemManutencao(){

        //TODOS os ID que passou ira para essa lista
        List<Integer> opcoesMaquina = new ArrayList<>();

        //Listar as Maquinas com status = Operacional
        MaquinaDAO maquinaDAO = new MaquinaDAO();
        List<Maquina> maquinas = maquinaDAO.listarMaquinasOperacional();

        //LISTA DE MAQUINAS
        for(Maquina maquina : maquinas){
            System.out.println("\n----- MAQUINAS -----");
            System.out.println("ID: " + maquina.getId());
            System.out.println("NOME MAQUINA: " + maquina.getNome());
            System.out.println("NOME SETOR: " + maquina.getSetor());
            System.out.println("STATUS: " + maquina.getStatus());
            System.out.println("------------------------------\n");

            opcoesMaquina.add(maquina.getId());
        }

        System.out.println("Digite o ID da sua Máquina para selecionar: ");
        int idMaquina = SC.nextInt();

        // Verificar se o ID é VALIDO
        if (opcoesMaquina.contains(idMaquina)) {
            List<Integer> opcoesTecnico = new ArrayList<>();
            TecnicoDAO tecnicoDAO = new TecnicoDAO();
            List<Tecnico> tecnicos = tecnicoDAO.listarTecnicos();

            //LISTA DE TECNICOS
            for (Tecnico tecnico : tecnicos) {
                System.out.println("\n----- TECNICOS -----");
                System.out.println("ID: " + tecnico.getId());
                System.out.println("NOME DO TÉCNICO: " + tecnico.getNome());
                System.out.println("ESPECIALIDADE: " + tecnico.getEspecialidade());
                System.out.println("------------------------------\n");

                opcoesTecnico.add(tecnico.getId());
            }

            System.out.println("Digite o ID do Tecnico para selecionar: ");
            int idTecnico = SC.nextInt();


            // Verifica se o ID do tecnico é valido
            if (opcoesTecnico.contains(idTecnico)) {
                OrdemManutencaoDAO ordemManutencaoDAO = new OrdemManutencaoDAO();
                OrdemManutencao ordem = new OrdemManutencao(idMaquina,idTecnico,LocalDate.now(), "PENDENTE");
                try {
                    ordemManutencaoDAO.inserirOrdem(ordem);
                    maquinaDAO.atualizarStatus(idMaquina);

                }catch(RuntimeException e){
                    e.printStackTrace();
                }
            }else {
                System.out.println("Opção Invalida!");
                criarOrdemManutencao();
            }
        }else {
            System.out.println("Opção Invalida!!");
            criarOrdemManutencao();
        }
    }

    public static void associarPecaOrdem(){

        List<Integer> opcoesMaquina = new ArrayList<>();

        OrdemManutencaoDAO ordemManutencaoDAO = new OrdemManutencaoDAO();
        List<OrdemManutencao> ordens = ordemManutencaoDAO.listarManutencaoPendente();

        for(OrdemManutencao ordem : ordens){
            System.out.println("\n----- ORDENS -----");
            System.out.println("ID ORDEM: " + ordem.getId());
            System.out.println("ID MÁQUINA: " + ordem.getIdMaquina());
            System.out.println("ID DO TECNICO: " + ordem.getIdTecnico());
            System.out.println("DATA SOLICITAÇÃO: " + ordem.getDataSolicitacao());
            System.out.println("STATUS: " + ordem.getStatus());
            System.out.println("------------------------------\n");

            opcoesMaquina.add(ordem.getId());
        }

        System.out.println("Digite o ID da Ordem para selecionar: ");
        int idOrdem = SC.nextInt();
        SC.nextLine();

        if(opcoesMaquina.contains(idOrdem)){
            boolean sair = false;

            while (!sair) {

                PecaDAO pecaDAO = new PecaDAO();
                List<Integer> opcoesPeca = new ArrayList<>();
                List<Peca> pecas = pecaDAO.listarPecas();

                OrdemPecaDAO ordemPecaDAO = new OrdemPecaDAO();
                for(Peca peca : pecas) {
                    if (!ordemPecaDAO.verificarOrdemEPeca(idOrdem, peca.getId())) {


                        System.out.println("\n----- PEÇAS -----");
                        System.out.println("ID ORDEM: " + peca.getId());
                        System.out.println("NOME: " + peca.getNome());
                        System.out.println("ESTOQUE: " + peca.getEstoque());
                        System.out.println("------------------------------\n");

                        opcoesPeca.add(peca.getId());
                    }
                }
                System.out.println("Digite a quantidade da peça que sera utilizado: ");
                double quantidadePeca = SC.nextDouble();
                SC.nextLine();

                System.out.println("Digite o ID da peça: ");
                int idPeca = SC.nextInt();

                double quantidadeEstoque = 0;

                for(Peca peca : pecas){
                    if (idPeca == peca.getId()){
                        quantidadeEstoque = peca.getEstoque();
                    }
                }

                if (quantidadeEstoque >= quantidadePeca){
                    OrdemPeca ordemPeca = new OrdemPeca(idOrdem,idPeca,quantidadePeca);
                    ordemPecaDAO.inserirOrdem(ordemPeca);

                    System.out.println("Deseja sair so Sistema? ");
                    System.out.println("1 - Sim ");
                    System.out.println("2 - Não ");
                    int opcaoSair = SC.nextInt();
                    SC.nextLine();

                    if(opcaoSair == 2){
                         sair = true;
                    }else {
                        System.out.println("Estoque Vazio!");
                        associarPecaOrdem();
                    }
                }else {
                    System.out.println("Opção Invalida!");
                }
            }
        }else{
            System.out.println("Opção Invalida!");
            associarPecaOrdem();
        }
    }
    public static void executarManutencao(){
        OrdemManutencaoDAO ordemDAO = new OrdemManutencaoDAO();
        List<Integer> opcoes = new ArrayList<>();
        List<OrdemManutencao> ordens = ordemDAO.listarManutencaoPendente();

        for(OrdemManutencao ordem : ordens){
            System.out.println("\n----- ORDENS -----");
            System.out.println("ID ORDEM: " + ordem.getId());
            System.out.println("ID MÁQUINA: " + ordem.getIdMaquina());
            System.out.println("ID DO TECNICO: " + ordem.getIdTecnico());
            System.out.println("DATA SOLICITAÇÃO: " + ordem.getDataSolicitacao());
            System.out.println("STATUS: " + ordem.getStatus());
            System.out.println("------------------------------\n");

            opcoes.add(ordem.getId());
        }

        System.out.println("Digite o ID da ordem para selecionar: ");
        int idOrdem = SC.nextInt();
        SC.nextLine();
        Map<Integer,Double > atualizacoes = new HashMap<>();

        PecaDAO pecaDAO = new PecaDAO();
        OrdemPecaDAO ordemPecaDAO = new OrdemPecaDAO();

        if(opcoes.contains(idOrdem)){
            List<OrdemPeca> ordemPecas = ordemPecaDAO.buscarPecaPorIdOrdemManutencao(idOrdem);

            for (OrdemPeca ordemPeca : ordemPecas){
                double estoque = pecaDAO.buscarEstoquePorId(ordemPeca.getIdPeca());
                if (estoque >= ordemPeca.getQuantidade()){

                    atualizacoes.put(ordemPeca.getIdPeca(), estoque-ordemPeca.getQuantidade());
                }else {
                    System.out.println("Estoque Insuficiente!!");
                    executarManutencao();
                }
            }

            for(Map.Entry<Integer,Double> entrada : atualizacoes.entrySet()){
                pecaDAO.atualizarEstoque(entrada.getKey(), entrada.getKey());
            }

            ordemDAO.atualizarStatusOrdem(idOrdem);
            MaquinaDAO maquinaDAO = new MaquinaDAO();

            int idMaquina = 0;

            for (OrdemManutencao ordem : ordens){
                if(ordem.getId() == idOrdem){
                    idMaquina = ordem.getIdMaquina();
                }
            }
            maquinaDAO.atualizarStatus(idMaquina,"OPERACIONAL");


        }else {
            System.out.println("ID Invalido!!");
            executarManutencao();
        }
    }
}