const el = id => document.getElementById(id);
let vinculo;
let polling;
let revisao = 0;
let painelAnterior;

async function api(path, payload) {
    const options = payload === undefined
        ? {cache: 'no-store'}
        : {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(payload)};
    const resposta = await fetch('/api/equipes/' + path, options);
    if (resposta.status === 204) return null;
    const dados = await resposta.json();
    if (!resposta.ok) {
        const erro = new Error(dados.mensagem || 'Não foi possível concluir a operação.');
        erro.status = resposta.status;
        throw erro;
    }
    return dados;
}

function mostrar(secao) {
    clearTimeout(polling);
    revisao++;
    painelAnterior = undefined;
    for (const id of ['access', 'employee', 'manager']) el(id).hidden = id !== secao;
    el('logout').hidden = secao === 'access';
    el('feedback').textContent = '';
    el('error').textContent = '';
}

function mostrarVinculo(ativo) {
    vinculo = ativo;
    el('employeeTitle').textContent = ativo ? ativo.equipe : 'Entrar na equipe';
    el('join').hidden = Boolean(ativo);
    el('membership').hidden = !ativo;
    el('joined').textContent = ativo ? 'Você está na equipe ' + ativo.equipe + '.' : '';
}

function mostrarPainel(equipes) {
    const assinatura = JSON.stringify(equipes);
    if (assinatura === painelAnterior) return;
    painelAnterior = assinatura;
    const painel = el('teams');
    painel.replaceChildren();
    if (equipes.length === 0) painel.textContent = 'Você ainda não gerencia nenhuma equipe.';
    for (const equipe of equipes) {
        const titulo = document.createElement('h2');
        titulo.textContent = equipe.equipe;
        const lista = document.createElement(equipe.membros.length ? 'ul' : 'p');
        if (!equipe.membros.length) lista.textContent = 'Nenhum membro ativo.';
        for (const membro of equipe.membros) {
            const item = document.createElement('li');
            item.textContent = membro.nome;
            lista.append(item);
        }
        painel.append(titulo, lista);
    }
}

function acompanharPainel(atual) {
    polling = setTimeout(async () => {
        try {
            const equipes = await api('painel');
            if (atual !== revisao) return;
            el('error').textContent = '';
            mostrarPainel(equipes);
        } catch (erro) {
            if (atual !== revisao) return;
            if (erro.status === 401 || erro.status === 403) {
                mostrar('access');
                el('teams').replaceChildren();
                return;
            }
            el('error').textContent = erro.message;
        }
        acompanharPainel(atual);
    }, 1000);
}

async function iniciar() {
    try {
        const ativo = await api('vinculo');
        mostrar('employee');
        mostrarVinculo(ativo);
    } catch (erro) {
        try {
            if (erro.status !== 403) throw erro;
            const equipes = await api('painel');
            mostrar('manager');
            mostrarPainel(equipes);
            acompanharPainel(revisao);
        } catch (falha) {
            mostrar('access');
            if (falha.status !== 401) el('error').textContent = falha.message;
        }
    }
}

el('login').onsubmit = async event => {
    event.preventDefault();
    const botao = event.submitter;
    botao.disabled = true;
    el('error').textContent = '';
    try {
        await api('demo/login', {usuario: el('user').value.trim(), senha: el('password').value});
        el('login').reset();
        await iniciar();
    } catch (erro) {
        el('error').textContent = erro.status === 404
            ? 'O login de demonstração está disponível com o perfil demo.'
            : erro.message;
    } finally {
        botao.disabled = false;
    }
};

el('join').onsubmit = async event => {
    event.preventDefault();
    const botao = event.submitter;
    botao.disabled = true;
    el('error').textContent = '';
    el('feedback').textContent = '';
    try {
        const ativo = await api('vinculo', {codigo: el('code').value.trim()});
        mostrarVinculo(ativo);
        el('join').reset();
        el('feedback').textContent = 'Ingresso confirmado.';
    } catch (erro) {
        if (erro.status === 409 || erro.status === 401) await iniciar();
        el('error').textContent = erro.message;
    } finally {
        botao.disabled = false;
    }
};

el('leave').onclick = () => {
    const dialogo = el('confirmation');
    dialogo.returnValue = 'cancel';
    el('confirmationText').textContent = 'Seu vínculo com ' + vinculo.equipe + ' será encerrado.';
    dialogo.showModal();
};

el('confirmation').onclose = async event => {
    const atual = vinculo;
    if (!atual) return;
    const confirmar = event.currentTarget.returnValue === 'confirm';
    el('leave').disabled = true;
    el('error').textContent = '';
    try {
        await api('vinculo/' + atual.id + '/saida', {confirmar});
        mostrarVinculo(confirmar ? null : atual);
        el('feedback').textContent = confirmar ? 'Você saiu da equipe ' + atual.equipe + '.' : 'Saída cancelada.';
    } catch (erro) {
        if (erro.status === 409 || erro.status === 401) await iniciar();
        el('error').textContent = erro.message;
    } finally {
        el('leave').disabled = false;
    }
};

el('logout').onclick = async () => {
    try {
        await api('demo/logout', {});
        mostrar('access');
        mostrarVinculo(null);
        el('teams').replaceChildren();
    } catch (erro) {
        el('error').textContent = erro.message;
    }
};

iniciar();
