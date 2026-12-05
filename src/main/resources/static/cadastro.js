const formulario = document.querySelector('#cadastro');
const botao = formulario.querySelector('button');
const erro = document.querySelector('#erro');
const sucesso = document.querySelector('#sucesso');
const confirmacao = document.querySelector('#confirmacao');

formulario.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    erro.textContent = '';
    sucesso.textContent = '';
    const dados = Object.fromEntries(new FormData(formulario));

    if (dados.senha !== confirmacao.value) {
        erro.textContent = 'As senhas devem ser iguais.';
        confirmacao.focus();
        return;
    }

    botao.disabled = true;
    try {
        const resposta = await fetch('/api/usuarios/cadastro', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dados)
        });
        if (resposta.status === 201) {
            formulario.reset();
            sucesso.textContent = 'Cadastro realizado com sucesso.';
            return;
        }
        const corpo = await resposta.json().catch(() => null);
        erro.textContent = corpo?.mensagem ?? 'Não foi possível concluir o cadastro. Tente novamente.';
    } catch {
        erro.textContent = 'Não foi possível conectar ao servidor. Tente novamente.';
    } finally {
        botao.disabled = false;
    }
});

botao.disabled = false;
