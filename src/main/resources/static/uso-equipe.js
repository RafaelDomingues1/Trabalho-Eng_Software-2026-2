const el = id => document.getElementById(id);
const NS = 'http://www.w3.org/2000/svg';
const CORES = ['#186453', '#bf782d', '#2d6bbf', '#8e44ad', '#c0392b', '#16a085', '#7f8c8d', '#d4a017'];
let equipes = [];
let requisicao = 0;

const fmt = minutos => Math.floor(minutos / 60) + 'h ' + (minutos % 60) + 'min';   // RN-1
const dataBr = iso => iso.split('-').reverse().join('/');

function no(tag, atributos = {}, texto) {
    const n = document.createElementNS(NS, tag);
    for (const k in atributos) n.setAttribute(k, atributos[k]);
    if (texto !== undefined) n.textContent = texto;
    return n;
}

function criar(tag, texto, classe) {
    const n = document.createElement(tag);
    if (texto !== undefined) n.textContent = texto;
    if (classe) n.className = classe;
    return n;
}

async function api(caminho) {
    const resposta = await fetch(caminho, {cache: 'no-store'});
    const dados = resposta.status === 204 ? null : await resposta.json();
    if (!resposta.ok) {
        const erro = new Error((dados && dados.mensagem) || 'Não foi possível carregar os dados.');
        erro.status = resposta.status;
        throw erro;
    }
    return dados;
}

function limpar() {
    el('aviso').textContent = '';
    el('erro').textContent = '';
    el('resultado').hidden = true;
}

const aviso = texto => { limpar(); el('aviso').textContent = texto; };
const erro = texto => { limpar(); el('erro').textContent = texto; };

function equipeAtual() {
    return equipes.find(e => e.id === el('equipe').value);
}

function preencherEquipes() {
    el('equipe').replaceChildren(...equipes.map(e => {
        const o = criar('option', e.equipe);
        o.value = e.id;
        return o;
    }));
}

function preencherColaboradores() {
    const membros = equipeAtual().membros;
    el('colaborador').replaceChildren(...membros.map(m => {
        const o = criar('option', m.nome);
        o.value = m.id;
        return o;
    }));
}

function atualizarCampos() {
    el('campoColaborador').hidden = el('visao').value !== 'INDIVIDUAL';
    const personalizado = el('periodo').value === 'PERSONALIZADO';
    el('campoInicio').hidden = !personalizado;
    el('campoFim').hidden = !personalizado;
}

async function carregar() {
    const atual = ++requisicao;
    limpar();
    const visao = el('visao').value;
    const periodo = el('periodo').value;
    const params = new URLSearchParams({visao, periodo});
    if (periodo === 'PERSONALIZADO') {
        const inicio = el('inicio').value;
        const fim = el('fim').value;
        if (!inicio || !fim) return aviso('Informe a data inicial e a data final para ver o gráfico.');
        if (inicio > fim) return erro('A data inicial não pode ser posterior à data final.');
        params.set('inicio', inicio);
        params.set('fim', fim);
    }
    if (visao === 'INDIVIDUAL') {
        if (!el('colaborador').value) return aviso('Esta equipe ainda não tem colaboradores vinculados.');
        params.set('colaboradorId', el('colaborador').value);
    }
    try {
        const resumo = await api('/api/equipes/' + el('equipe').value + '/uso?' + params);
        if (atual !== requisicao) return;
        desenhar(resumo);
    } catch (falha) {
        if (atual !== requisicao) return;
        if (falha.status === 401 || falha.status === 403) { location.href = 'equipe.html'; return; }
        erro(falha.message);
    }
}

function desenhar(resumo) {
    if (resumo.semDados) return aviso(resumo.mensagem);              // RN-7
    const consolidada = resumo.visao === 'CONSOLIDADA';
    const cartoes = [
        ['Período', dataBr(resumo.inicio) + (resumo.inicio === resumo.fim ? '' : ' a ' + dataBr(resumo.fim))],
        [consolidada ? 'Tempo total da equipe' : 'Tempo total de ' + resumo.colaborador, resumo.totalFormatado]
    ];
    if (consolidada) cartoes.push(['Média por colaborador', resumo.mediaFormatada]);
    el('cards').replaceChildren(...cartoes.map(([rotulo, valor]) => {
        const c = criar('div', undefined, 'card');
        c.append(criar('small', rotulo), criar('strong', valor));
        return c;
    }));
    el('barras').replaceChildren(barras(resumo.porDia, resumo.porPrograma));
    legendaBarras('legendaBarras', resumo.porPrograma);
    el('secaoPizza').hidden = consolidada;
    el('secaoColaboradores').hidden = !consolidada;
    if (consolidada) {
        listaColaboradores(resumo.porColaborador, resumo.porPrograma);
        legendaBarras('legendaColaboradores', resumo.porPrograma);
    }
    else pizza(resumo.porPrograma);
    el('resultado').hidden = false;
}

const corDoPrograma = indice => CORES[indice % CORES.length];

// RN-3 e RN-4: barras empilhadas, o total do dia dividido por aplicativo
function barras(dias, programas) {
    const W = 760, H = 320, m = {t: 16, r: 12, b: 46, l: 78};
    const maximo = Math.max(...dias.map(d => d.minutos), 1);
    const passos = [10, 15, 30, 60, 120, 180, 240, 360, 480, 720, 1440];
    const passo = passos.find(p => p * 4 >= maximo) || Math.ceil(maximo / 4 / 1440) * 1440;
    const topo = Math.ceil(maximo / passo) * passo;
    const largura = W - m.l - m.r, altura = H - m.t - m.b;
    const y = v => m.t + altura - (v / topo) * altura;
    const fatia = largura / dias.length;
    const bw = Math.min(fatia * 0.7, 56);
    const svg = no('svg', {viewBox: `0 0 ${W} ${H}`, role: 'img',
        'aria-label': 'Gráfico de barras com o tempo de uso por dia'});
    for (let v = 0; v <= topo; v += passo) {
        svg.append(no('line', {x1: m.l, x2: W - m.r, y1: y(v), y2: y(v), stroke: '#d9e2d9'}),
            no('text', {x: m.l - 8, y: y(v) + 4, 'text-anchor': 'end', 'font-size': 12, fill: '#4b6965'}, fmt(v)));
    }
    const salto = Math.ceil(dias.length / 12);
    dias.forEach((d, i) => {
        const x = m.l + fatia * i + (fatia - bw) / 2;
        let base = 0;
        programas.forEach((programa, indice) => {
            const segmento = d.programas.find(s => s.nome === programa.nome);
            if (!segmento) return;
            const topoSegmento = y(base + segmento.minutos);
            const retangulo = no('rect', {x, y: topoSegmento, width: bw, height: y(base) - topoSegmento,
                fill: corDoPrograma(indice), stroke: '#fff', 'stroke-width': 1});
            retangulo.append(no('title', {}, dataBr(d.dia) + ' · ' + segmento.nome + ': ' + segmento.formatado
                + ' (total do dia: ' + d.formatado + ')'));
            svg.append(retangulo);
            base += segmento.minutos;
        });
        if (i % salto === 0) {
            svg.append(no('text', {x: x + bw / 2, y: H - m.b + 18, 'text-anchor': 'middle',
                'font-size': 12, fill: '#4b6965'}, d.dia.slice(8) + '/' + d.dia.slice(5, 7)));
        }
    });
    return svg;
}

function legendaBarras(id, programas) {
    el(id).replaceChildren(...programas.map((p, i) => {
        const item = criar('li');
        const cor = criar('i');
        cor.style.background = corDoPrograma(i);
        item.append(cor, criar('span', p.nome));
        return item;
    }));
}

// RN-3: proporção de tempo por aplicativo
function pizza(fatias) {
    const R = 100, C = 110;
    const total = fatias.reduce((s, f) => s + f.minutos, 0);
    const svg = no('svg', {viewBox: '0 0 220 220', role: 'img',
        'aria-label': 'Gráfico de pizza com a proporção de tempo por aplicativo'});
    let angulo = -Math.PI / 2;
    fatias.forEach((f, i) => {
        const cor = corDoPrograma(i);
        let forma;
        if (fatias.length === 1) {
            forma = no('circle', {cx: C, cy: C, r: R, fill: cor});
        } else {
            const fim = angulo + (f.minutos / total) * 2 * Math.PI;
            const p = a => [C + R * Math.cos(a), C + R * Math.sin(a)];
            const [x1, y1] = p(angulo), [x2, y2] = p(fim);
            forma = no('path', {d: `M${C} ${C} L${x1} ${y1} A${R} ${R} 0 ${fim - angulo > Math.PI ? 1 : 0} 1 ${x2} ${y2} Z`,
                fill: cor, stroke: '#fff', 'stroke-width': 2});
            angulo = fim;
        }
        forma.append(no('title', {}, f.nome + ': ' + f.formatado + ' (' + f.percentual + '%)'));
        svg.append(forma);
    });
    el('pizza').replaceChildren(svg);
    el('legenda').replaceChildren(...fatias.map((f, i) => {
        const item = criar('li');
        const cor = criar('i');
        cor.style.background = corDoPrograma(i);
        item.append(cor, criar('span', f.nome), criar('span', f.formatado + ' · ' + f.percentual + '%'));
        return item;
    }));
}

// RN-4: tempo por colaborador, dividido por aplicativo, para contextualizar a média da equipe
function listaColaboradores(lista, programas) {
    const maximo = Math.max(...lista.map(c => c.minutos), 1);
    el('colaboradoresLista').replaceChildren(...lista.map(c => {
        const item = criar('li');
        const trilho = criar('div', undefined, 'trilho');
        programas.forEach((programa, indice) => {
            const segmento = c.programas.find(s => s.nome === programa.nome);
            if (!segmento) return;
            const parte = criar('div');
            parte.style.width = (segmento.minutos / maximo * 100) + '%';
            parte.style.background = corDoPrograma(indice);
            parte.title = c.nome + ' · ' + segmento.nome + ': ' + segmento.formatado;
            trilho.append(parte);
        });
        item.append(criar('span', c.nome), trilho, criar('span', c.formatado));
        return item;
    }));
}

async function iniciar() {
    try {
        equipes = await api('/api/equipes/painel');
    } catch (falha) {
        if (falha.status === 401 || falha.status === 403) { location.href = 'equipe.html'; return; }   // PC-1
        return erro(falha.message);
    }
    if (!equipes.length) return aviso('Você ainda não gerencia nenhuma equipe.');
    preencherEquipes();
    preencherColaboradores();
    atualizarCampos();
    carregar();
}

el('equipe').onchange = () => { preencherColaboradores(); carregar(); };
el('visao').onchange = () => { atualizarCampos(); carregar(); };
for (const id of ['colaborador', 'periodo', 'inicio', 'fim']) {
    el(id).onchange = () => { atualizarCampos(); carregar(); };
}

iniciar();
