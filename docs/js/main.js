// Redes inventadas para o exemplo do topo. Um site não tem acesso ao
// rádio Wi-Fi, então a leitura de verdade só existe no app.
var REDES = [
  { ssid: 'Apto 72', bssid: '02:1a:4c:10:72:01', dbm: -48, canal: 1, cripto: 'WPA3', wps: false, risco: 'baixo',
    nota: 'Risco baixo. É o protocolo atual e resiste a tentativas de adivinhar a senha fora da rede.', link: ['#handshake', 'O que muda no WPA3'] },
  { ssid: 'Casa Souza', bssid: '02:1a:4c:33:0b:9e', dbm: -55, canal: 6, cripto: 'WPA2', wps: true, risco: 'baixo',
    nota: 'Risco baixo se a senha for forte, mas o WPS está ativo. Se a rede fosse sua, valeria desligá-lo no roteador.', link: ['#wps', 'Por que desligar o WPS'] },
  { ssid: 'Padaria Central', bssid: '02:1a:4c:7f:21:c4', dbm: -63, canal: 11, cripto: 'Aberta (sem senha)', wps: false, risco: 'alto',
    nota: 'Risco alto. Sem senha não há criptografia no Wi-Fi, e qualquer um pode criar uma rede com o mesmo nome.', link: ['#evil_twin', 'Como funciona uma rede falsa'] },
  { ssid: 'roteador-antigo', bssid: '02:1a:4c:05:e8:3d', dbm: -71, canal: 9, cripto: 'WEP', wps: false, risco: 'alto',
    nota: 'Risco alto. O WEP está quebrado desde cerca de 2001. O roteador precisa ser reconfigurado ou trocado.', link: ['#protocolos', 'Comparar os protocolos'] },
  { ssid: 'Sala 3', bssid: '02:1a:4c:91:44:07', dbm: -78, canal: 3, cripto: 'WPA', wps: false, risco: 'medio',
    nota: 'Risco médio-alto. O WPA original é obsoleto. O caminho é mudar para WPA2 ou WPA3.', link: ['#protocolos', 'Comparar os protocolos'] }
];

(function grafico() {
  var svg = document.getElementById('canais');
  var ficha = document.getElementById('ficha');
  if (!svg || !ficha) return;
  var NS = 'http://www.w3.org/2000/svg';
  var escolhida = 1;

  function el(nome, attrs, pai, texto) {
    var e = document.createElementNS(NS, nome);
    for (var k in attrs) e.setAttribute(k, attrs[k]);
    if (texto) e.textContent = texto;
    pai.appendChild(e);
    return e;
  }

  // Mesmos cortes do app: até -60 dBm é bom, até -75 é médio.
  function sinal(dbm) { return dbm >= -60 ? 'bom' : dbm >= -75 ? 'médio' : 'fraco'; }

  function mostrar(i) {
    escolhida = i;
    var r = REDES[i];
    svg.querySelectorAll('.rede').forEach(function (g) {
      g.setAttribute('aria-pressed', String(Number(g.dataset.i) === i));
    });
    ficha.querySelector('h2').textContent = r.ssid;
    var campos = { cripto: r.cripto, sinal: r.dbm + ' dBm, ' + sinal(r.dbm), canal: r.canal, wps: r.wps ? 'Ativo' : 'Não anunciado', bssid: r.bssid };
    for (var c in campos) ficha.querySelector('[data-c="' + c + '"]').textContent = campos[c];
    ficha.querySelector('[data-c="cripto"]').className = r.risco + '-t';
    ficha.querySelector('[data-c="wps"]').className = r.wps ? 'alto-t' : '';
    ficha.querySelector('.explica').textContent = r.nota;
    var a = ficha.querySelector('a');
    a.href = r.link[0];
    a.textContent = r.link[1];
  }

  function desenhar() {
    var L = svg.clientWidth, A = svg.clientHeight, esq = 34, topo = 30;
    if (!L) return;
    svg.setAttribute('viewBox', '0 0 ' + L + ' ' + A);
    svg.textContent = '';
    var x = function (canal) { return esq + (canal + 1.6) * (L - esq) / 15.4; };
    var y = function (dbm) { return topo + (-44 - dbm) * (A - topo) / 46; };

    [-50, -60, -70, -80].forEach(function (d) {
      el('line', { x1: esq, x2: L, y1: y(d), y2: y(d), 'class': 'grade' }, svg);
      el('text', { x: 0, y: y(d) + 5, 'class': 'eixo' }, svg, String(d));
    });
    for (var c = 1; c <= 13; c++) {
      el('text', { x: x(c), y: A + 26, 'class': 'eixo', 'text-anchor': 'middle' }, svg, String(c));
    }
    REDES.forEach(function (r, i) {
      var g = el('g', { 'class': 'rede ' + r.risco, tabindex: 0, role: 'button', 'data-i': i,
        'aria-label': r.ssid + ', ' + r.cripto + ', canal ' + r.canal }, svg);
      var t = y(r.dbm), p = function (d) { return x(r.canal + d).toFixed(1); };
      el('path', { d: 'M' + p(-2.4) + ',' + A + 'C' + p(-1.9) + ',' + A + ' ' + p(-2.1) + ',' + t + ' ' + p(-1.4) + ',' + t +
        'H' + p(1.4) + 'C' + p(2.1) + ',' + t + ' ' + p(1.9) + ',' + A + ' ' + p(2.4) + ',' + A }, g);
      el('text', { x: x(r.canal), y: t - 9 }, g, r.ssid);
      g.addEventListener('click', function () { mostrar(i); });
      g.addEventListener('keydown', function (ev) {
        if (ev.key === 'Enter' || ev.key === ' ') { ev.preventDefault(); mostrar(i); }
      });
    });
    mostrar(escolhida);
  }

  desenhar();
  var larguraAnterior = svg.clientWidth;
  window.addEventListener('resize', function () {
    if (svg.clientWidth !== larguraAnterior) { larguraAnterior = svg.clientWidth; desenhar(); }
  });
})();

// Mesma conta de PasswordStrengthAnalyzer.kt. Se mudar lá, mude aqui.
function analisarSenha(senha) {
  var letras = Array.from(senha);
  var minuscula = /\p{Lowercase}/u.test(senha), maiuscula = /\p{Uppercase}/u.test(senha);
  var numero = /\p{Nd}/u.test(senha), simbolo = /[^\p{L}\p{Nd}]/u.test(senha);
  var alfabeto = (minuscula ? 26 : 0) + (maiuscula ? 26 : 0) + (numero ? 10 : 0) + (simbolo ? 32 : 0);
  var bits = alfabeto ? letras.length * Math.log2(alfabeto) : 0;
  var forca = bits < 28 ? 'Muito fraca' : bits < 36 ? 'Fraca' : bits < 60 ? 'Moderada' : bits < 80 ? 'Forte' : 'Muito forte';

  var dicas = [];
  if (letras.length < 12) dicas.push('Use pelo menos 12 a 16 caracteres (o Wi-Fi aceita até 63).');
  if (!numero) dicas.push('Inclua números.');
  if (!maiuscula) dicas.push('Inclua letras maiúsculas.');
  if (!simbolo) dicas.push('Inclua símbolos.');
  var comum = ['1234', 'senha', 'password', 'wifi', 'admin', 'qwerty', '0000'].some(function (p) {
    return senha.toLowerCase().includes(p);
  });
  if (comum) dicas.push('Evite padrões comuns, como datas, sequências, “1234” ou o nome do provedor.');
  if (!dicas.length) dicas.push('Boa senha. Use só nesse roteador, sem repetir em outros serviços.');

  return {
    bits: bits, forca: forca, dicas: dicas,
    tempos: [1, 1e10, 1e12].map(function (porSegundo) { return duracao(Math.pow(2, bits) / 2 / porSegundo); })
  };
}

function duracao(s) {
  if (!isFinite(s)) return 'incalculável';
  var anos = s / (3600 * 24 * 365.25);
  function q(n, um, varios) { n = Math.floor(n); return n + ' ' + (n === 1 ? um : varios); }
  if (s < 1) return 'menos de 1 segundo';
  if (s < 60) return q(s, 'segundo', 'segundos');
  if (s < 3600) return q(s / 60, 'minuto', 'minutos');
  if (s < 86400) return q(s / 3600, 'hora', 'horas');
  if (anos < 1) return q(s / 86400, 'dia', 'dias');
  if (anos < 1e3) return q(anos, 'ano', 'anos');
  if (anos < 1e6) return Math.floor(anos / 1e3) + ' mil anos';
  return 'mais de 1 milhão de anos';
}

(function senha() {
  var campo = document.getElementById('campo-senha');
  if (!campo) return;
  var botao = document.getElementById('mostrar');
  var saida = document.getElementById('forca');
  var barra = document.querySelector('.regua i');
  var tempos = document.querySelectorAll('[data-tempo]');
  var lista = document.getElementById('dicas');

  function atualizar() {
    var v = campo.value;
    var r = v ? analisarSenha(v) : null;
    saida.textContent = r ? r.forca + ', ' + r.bits.toFixed(1).replace('.', ',') + ' bits' : 'Digite para ver a força';
    barra.style.width = r ? Math.min(100, r.bits) + '%' : '0';
    tempos.forEach(function (td, i) { td.textContent = r ? r.tempos[i] : '–'; });
    lista.textContent = '';
    (r ? r.dicas : ['As sugestões aparecem aqui conforme você digita.']).forEach(function (d) {
      var li = document.createElement('li');
      li.textContent = d;
      lista.appendChild(li);
    });
  }
  campo.addEventListener('input', atualizar);
  botao.addEventListener('click', function () {
    var visivel = campo.type === 'text';
    campo.type = visivel ? 'password' : 'text';
    botao.textContent = visivel ? 'Mostrar' : 'Ocultar';
  });
  atualizar();
})();

// Abre o tópico quando o link aponta para ele (#wps, #krack...).
(function topicos() {
  function abrir() {
    var alvo = location.hash.length > 1 && document.getElementById(decodeURIComponent(location.hash.slice(1)));
    if (alvo && alvo.tagName === 'DETAILS') { alvo.open = true; alvo.scrollIntoView(); }
  }
  window.addEventListener('hashchange', abrir);
  abrir();
})();
