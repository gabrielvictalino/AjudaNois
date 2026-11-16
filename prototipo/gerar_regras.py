"""Gera regras.js a partir de funcionalidades_oficiais.md.

Rode de novo sempre que as regras mudarem:
    python prototipo/gerar_regras.py
"""
import json
import re
from pathlib import Path

AQUI = Path(__file__).resolve().parent
MD = AQUI.parent / 'funcionalidades_oficiais.md'
SAIDA = AQUI / 'regras.js'


def limpa(linha):
    linha = re.sub(r'\*\*(.+?)\*\*', r'\1', linha)
    return linha.replace('`', '').strip()


def ler(md):
    regras = {}
    cod = None
    atual = None
    for linha in md.splitlines():
        m = re.match(r'^## ((?:F|EX)\d\d) - (.+)$', linha)
        if m:
            cod = m.group(1)
            regras[cod] = {'nome': m.group(2).strip(), 'regras': []}
            atual = None
            continue
        if cod is None:
            continue
        m = re.match(r'^#### (RN\d+|R\d+) - (.+)$', linha)
        if m:
            atual = {'cod': m.group(1), 'tit': m.group(2).strip(), 'linhas': []}
            regras[cod]['regras'].append(atual)
            continue
        if linha.startswith('#') or linha.strip() == '---':
            atual = None
            continue
        if atual is None or not linha.strip():
            continue
        if linha.startswith('|'):
            # Markdown table: skip the header and separator rows, turn the others into list items.
            celulas = [limpa(c) for c in linha.strip().strip('|').split('|')]
            if set(''.join(celulas)) <= set('-: '):
                continue
            atual.setdefault('_tabela', 0)
            atual['_tabela'] += 1
            if atual['_tabela'] > 1:
                atual['linhas'].append('- ' + ': '.join(celulas))
            continue
        atual['linhas'].append(limpa(linha))
    return regras


def main():
    regras = ler(MD.read_text(encoding='utf-8'))
    for f in regras.values():
        for r in f['regras']:
            r.pop('_tabela', None)
        f['regras'].sort(key=lambda r: int(re.sub(r'\D', '', r['cod'])))
    js = ('// Gerado por gerar_regras.py a partir de funcionalidades_oficiais.md. Não edite à mão.\n'
          'const REGRAS = ' + json.dumps(regras, ensure_ascii=False, indent=1) + ';\n')
    SAIDA.write_text(js, encoding='utf-8')
    print(', '.join(f"{c}: {len(v['regras'])}" for c, v in regras.items()))


if __name__ == '__main__':
    main()
