class PermissaoView {
    mostrar(etapa) {
        document.querySelectorAll("section").forEach(secao => secao.hidden = secao.id !== etapa);
    }

    explicarColeta() { this.mostrar("explicacao"); }
    oferecerNovaTentativa() { this.mostrar("negado"); }
    confirmarMonitoramento(intervalo) {
        const hora = data => new Date(data).toLocaleTimeString("pt-BR", {hour:"2-digit", minute:"2-digit"});
        document.querySelector("#registro").textContent =
            intervalo.aplicativo + " · " + hora(intervalo.inicio) + "–" + hora(intervalo.fim) + " · 5 min";
        this.mostrar("ativo");
    }

    atualizar(tela) {
        if (tela.etapa === "ativo") this.confirmarMonitoramento(tela.intervalo);
        else if (tela.etapa === "negado") this.oferecerNovaTentativa();
        else this.explicarColeta();
    }
}

const view = new PermissaoView();
async function api(rota, metodo) {
    const resposta = await fetch("/api/monitoramento" + rota, {method: metodo});
    if (!resposta.ok) throw new Error("Falha ao acessar a demonstração. Atualize a página e tente novamente.");
    return resposta;
}

async function executar(acao) {
    const botoes = document.querySelectorAll("button");
    botoes.forEach(botao => botao.disabled = true);
    const erro = document.querySelector("#erro");
    erro.textContent = "";
    try { await acao(); } catch (e) { erro.textContent = e.message; }
    finally { botoes.forEach(botao => botao.disabled = false); }
}

const permitir = document.querySelector("#permitir");
document.querySelectorAll("[data-solicitar]").forEach(botao => {
    botao.onclick = () => executar(async () => {
        const resposta = await api("/solicitar", "POST");
        permitir.checked = (await resposta.text()).includes("CONCEDIDA");
        view.mostrar("configuracoes");
    });
});
document.querySelector("#voltar").onclick = () => executar(async () => {
    const escolha = permitir.checked ? "CONCEDIDA" : "NEGADA";
    await api("/simulador?escolha=" + escolha, "POST");
    view.atualizar(await (await api("/retornar", "POST")).json());
});
executar(async () => view.atualizar(await (await api("", "GET")).json()));
