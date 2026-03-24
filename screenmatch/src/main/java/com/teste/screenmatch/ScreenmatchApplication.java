package com.teste.screenmatch;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.teste.screenmatch.model.DadosSeries;
import com.teste.screenmatch.service.ConsumoApi;
import com.teste.screenmatch.service.ConverteDados;

@SpringBootApplication
public class ScreenmatchApplication  implements CommandLineRunner{

	public static void main(String[] args) {
		SpringApplication.run(ScreenmatchApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		var consumoApi = new ConsumoApi();
		var json = consumoApi.obterDados("http://www.omdbapi.com/?t=the+pitt&apikey=7b32e23c");
		System.out.println(json);

		ConverteDados conversor = new ConverteDados();
		DadosSeries dados = conversor.obterDados(json, DadosSeries.class);
		System.out.println(dados);
	}

}
