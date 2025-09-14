package controller;

import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

import javax.management.monitor.StringMonitor;

public class ThreadRequisicao extends Thread {
	
	private int idRequisicao;
	private static double resultado;
	private Semaphore semaforo;
	
	public ThreadRequisicao(int idRequisicao, Semaphore semaforo) {
		this.idRequisicao = idRequisicao;
		this.semaforo = semaforo;
	}
	
	@Override
	public void run() {
		try {
			if(idRequisicao % 3 == 1) {
				realizarCalculos(0.2d, 1.0d);
				transacaoNoBD(1.0d);
				realizarCalculos(0.2d, 1.0d);
				transacaoNoBD(1.0d);
			}
		}catch(Exception e) {
			String msg = e.getMessage();
			System.err.println(msg);
		}
	}

	private void transacaoNoBD(double tempo) {
		System.out.printf("[%s | idRequisicao %d] Aguardando acesso ao BD...%n", getName(), idRequisicao);

		try {
			semaforo.acquire(); 
			long duracaoMs = (long) (tempo * 1000);
			System.out.printf("[%s | idRequisicao %d] Iniciando transação BD (%.3f s) - ACESSO CONCEDIDO.%n", getName(), idRequisicao, duracaoMs);
			Thread.sleep(duracaoMs);
			System.out.printf("[%s | idRequisicao %d] Finalizou transação BD.%n", getName(), idRequisicao);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			semaforo.release();
		}
	}

	private void realizarCalculos(double min, double max) {
		double tempoSegundos = ThreadLocalRandom.current().nextDouble(min,max);
		long tempoMs = (long) (tempoSegundos * 1000);
		try {
			System.out.printf("[%s | idRequisicao %d] Iniciando cálculo (%.3f s)...%n", getName(), idRequisicao, tempoMs);
			Thread.sleep(tempoMs);
			System.out.printf("[%s | idRequisicao %d] Finalizou cálculo (%.3f s).%n", getName(), idRequisicao, tempoMs);
		}catch(Exception e) {
			String msg = e.getMessage();
			System.err.println(msg);
		}
	}
}
