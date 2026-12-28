// Preenche os links de GitHub/download automaticamente a partir da URL do
// GitHub Pages (usuario.github.io/repositorio), sem precisar editar o
// HTML manualmente depois de publicar o repositório.
(function () {
  var host = window.location.hostname; // ex: usuario.github.io
  var pathParts = window.location.pathname.split('/').filter(Boolean);

  var repoOwner = host.endsWith('.github.io') ? host.replace('.github.io', '') : null;
  var repoName = pathParts.length > 0 ? pathParts[0] : null;

  if (repoOwner && repoName) {
    var repoUrl = 'https://github.com/' + repoOwner + '/' + repoName;
    var releasesUrl = repoUrl + '/releases/latest';

    document.querySelectorAll('#repo-link, #repo-link-2').forEach(function (el) {
      el.href = repoUrl;
    });
    document.querySelectorAll('#download-link, #download-link-2').forEach(function (el) {
      el.href = releasesUrl;
    });
  }
  // Se não conseguir inferir (ex: aberto localmente como arquivo), os
  // links mantêm o placeholder "https://github.com/" definido no HTML -
  // lembre-se de ajustá-los manualmente nesse caso.
})();
