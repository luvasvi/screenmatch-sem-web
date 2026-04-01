package com.teste.screenmatch.principal;

import java.util.List;
/*import java.time.LocalDate;*/
/*import java.time.format.DateTimeFormatter*/
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Optional;

import com.teste.screenmatch.model.DadosEpisodios;
import com.teste.screenmatch.model.DadosSeries;
import com.teste.screenmatch.model.DadosTemporadas;
import com.teste.screenmatch.model.Episodio;
/*import com.teste.screenmatch.model.Episodio;*/
import com.teste.screenmatch.service.ConsumoApi;
import com.teste.screenmatch.service.ConverteDados;

public class Principal {

    private Scanner scanner = new Scanner(System.in);
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();
    private final String ENDERECO = "https://www.omdbapi.com/?t=";
    private final String APIKEY = "&apikey=7b32e23c";


        public void exibeMenu(){
            System.out.println("Digite o nome da série para a buscar: ");
            var nomeSerie = scanner.nextLine();
		    var json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+")+ APIKEY);

		    DadosSeries dados = conversor.obterDados(json, DadosSeries.class);
		    System.out.println(dados);
            DadosEpisodios dadosEpisodios = conversor.obterDados(json, DadosEpisodios.class);
		    System.out.println(dadosEpisodios);

            
            List<DadosTemporadas> temporadas = new ArrayList<>();

		for (int i = 1; i<=dados.totalTemporadas(); i++){
		json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") +"&season=" + i + APIKEY);
		DadosTemporadas dadosTemporadas = conversor.obterDados(json, DadosTemporadas.class);
		temporadas.add(dadosTemporadas);

		}
		temporadas.forEach(System.out::println);
        
        temporadas.forEach(t -> t.episodios().forEach(e -> System.out.println(e.titulo()))); {
            
        };

        List<DadosEpisodios> dadosEpisodio = temporadas.stream()
        .flatMap(t -> t.episodios().stream())
        .collect(Collectors.toList());


        System.out.println("\nTop 10 Episodios");
        dadosEpisodio.stream()
        .filter(e -> !e.avaliacao().equalsIgnoreCase("N/A"))
        .sorted(Comparator.comparing(DadosEpisodios::avaliacao).reversed())
        .limit(10)
        .map(e -> e.titulo().toUpperCase())
        .forEach(System.out::println);


        List<Episodio> episodios = temporadas.stream()
        .flatMap(t -> t.episodios().stream()
            .map(d -> new Episodio(t.numero(), d))
        ).collect(Collectors.toList());
        episodios.forEach(System.out::println);

        System.out.println("Digite um trecho do título do episódio");
        var trechoTitulo = scanner.nextLine();
        Optional<Episodio> episodioBuscado = episodios.stream()
        .filter(e -> e.getTitulo().toUpperCase().contains(trechoTitulo.toUpperCase()))
        .findFirst();
        if(episodioBuscado.isPresent()){
        System.out.println("Episódio encontrado!");
        System.out.println("Temporada: " + episodioBuscado.get().getTemporada());
        } 
            else {
            System.out.println("Episódio não encontrado!");
        }


       /* System.out.println("A partir de que ano você deseja ver os episodios? ");
        var ano = scanner.nextInt();
        scanner.nextLine();

        LocalDate dataBusca = LocalDate.of(ano, 1, 2);

        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        episodios.stream()
            .filter(e -> e.getDataLancamento() != null &&  e.getDataLancamento().isAfter(dataBusca))
            .forEach(e -> System.out.println(
                "Temporada: " + e.getTemporada() +
                "Episodio: " + e.getTitulo() +
                "Data Lançamento: " + e.getDataLancamento().format(formatador)
           ));*/

            Map<Integer, Double> avaliacoesPorTemporada = episodios.stream()
            .filter(e -> e.getAvaliacao() > 0.0)
            .collect(Collectors.groupingBy(Episodio::getTemporada, 
            Collectors.averagingDouble(Episodio::getAvaliacao)));
            System.out.println(avaliacoesPorTemporada);

            DoubleSummaryStatistics est = episodios.stream()
                .filter(e -> e.getAvaliacao() > 0.0)
                .collect(Collectors.summarizingDouble(Episodio::getAvaliacao));
            System.out.println("Média: " + est.getAverage());
            System.out.println("Melhor episodio: " + est.getMax());
            System.out.println("Pior episodio:" + est.getMin());
            System.out.println("Quantidade de episodios: " + est.getCount());
    }
}

