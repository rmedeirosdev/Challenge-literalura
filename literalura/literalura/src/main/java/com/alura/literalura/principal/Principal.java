package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LivroRepository;
import com.alura.literalura.service.ConsumoApi;
import com.alura.literalura.service.ConverteDados;

import java.net.URLEncoder;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private final Scanner LEITURA = new Scanner(System.in);
    private final ConsumoApi CONSUMO = new ConsumoApi();
    private final ConverteDados CONVERSOR = new ConverteDados();
    private final LivroRepository repositorioLivro;
    private final AutorRepository repositorioAutor;

    public Principal(LivroRepository repositorioLivro, AutorRepository repositorioAutor) {
        this.repositorioLivro = repositorioLivro;
        this.repositorioAutor = repositorioAutor;
    }

    public void exibeMenu() {
        int opcao = -1;

        while (opcao != 0) {
            var menu = """
                    \n
                    ======================================
                                  LiterAlura
                    ======================================
                    \n
                    --- Selecione uma opção ---
                    
                    1 - Buscar livro pelo Título
                    2 - Lista livros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos em um determinado ano
                    5 - Listar livros em um determinado idioma
                    
                    0 - Sair
                    """;
            System.out.println(menu);
            try {
                opcao = LEITURA.nextInt();
                LEITURA.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Tente pelos números do menu!");
            }

            switch (opcao) {
                case 1:
                    buscarLivroPorTitulo();
                    break;
                case 2:
                    listarLivrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivos();
                    break;
                case 5:
                    listarLivroIdioma();
                    break;
                case 0:
                    System.out.println("\nSaindo...");
                    break;
                default:
                    System.out.println("\nOpção Inválida!");
            }
        }
    }

    private void listarLivroIdioma() {
        System.out.println("Digite o Idioma que deseja buscar!");
        String idioma = LEITURA.nextLine();
        List<Livro> livrosListados = repositorioLivro.findByIdioma(idioma);
        if (!livrosListados.isEmpty()) {
            System.out.println("\n----- Livros em " + idioma + " -----");
            livrosListados.forEach(System.out::println);
        } else {
            System.out.println("\n Nada aqui, por enquanto!");
        }

    }


    private void buscarLivroPorTitulo() {
        String url = "https://gutendex.com/books/?search=";
        System.out.println("Digite o título do livro que deseja buscar: ");
        String titulo = LEITURA.nextLine();

        if (!titulo.isEmpty()) {
            var json = CONSUMO.obterDados(url + URLEncoder.encode(titulo));
            var dados = CONVERSOR.converterDados(json, ResultadoApi.class);
            Optional<DadosLivro> livroBuscado = dados.results().stream()
                    .filter(l -> l.titulo().toLowerCase().contains(titulo.toLowerCase()))
                    .findFirst();

            if (livroBuscado.isPresent()) {
                DadosLivro dadosLivro = livroBuscado.get();

                Optional<Livro> livroExistente = repositorioLivro.findByTituloIgnoreCase(dadosLivro.titulo());
                if (livroExistente.isPresent()) {
                    System.out.println("Este livro já está registrado no banco de dados!");
                    return;
                }

                DadosAutor dadosAutor = dadosLivro.autores().get(0);


                Optional<Autor> autorExistente = repositorioAutor.findByNomeIgnoreCase(dadosAutor.nome());
                Autor autor;

                if (autorExistente.isPresent()) {
                    autor = autorExistente.get();
                } else {
                    autor = new Autor(dadosAutor);
                    autor = repositorioAutor.save(autor);
                }
                Livro livro = new Livro(dadosLivro);
                livro.setAutor(autor);

                repositorioLivro.save(livro);

                System.out.println("Livro encontrado e salvo com sucesso!");
                System.out.println("Título: " + livro.getTitulo());
                System.out.println("Autor: " + autor.getNome());
            } else {
                System.out.println("Livro não encontrado!");
            }
        } else {
            System.out.println("Por favor, digite um título válido!");
        }
    }

    private void listarLivrosRegistrados() {
        List<Livro> livros = repositorioLivro.findAll();
        if (!livros.isEmpty()) {
            System.out.println("\n----- Livros Registrados -----");
            livros.forEach(System.out::println);
        } else {
            System.out.println("\n Nada aqui, por enquanto!");
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = repositorioAutor.findAll();
        if (!autores.isEmpty()) {
            System.out.println("\n----- Autores Registrados -----");
            autores.forEach(System.out::println);
        } else {
            System.out.println("\n Nada aqui, por enquanto!");
        }
    }


    private void listarAutoresVivos() {
        System.out.println("Digite o ano que deseja consultar:");
        String ano = LEITURA.nextLine();
        List<Autor> autores = repositorioAutor.findByAnoVida(ano);
        if (!autores.isEmpty()) {
            System.out.println("\n----- Autores Vivos em " + ano + " -----");
            autores.forEach(System.out::println);
        } else {
            System.out.println("\n Nada aqui, por enquanto!");
        }
    }
}