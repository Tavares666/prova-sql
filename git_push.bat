@echo off
chcp 65001 > nul
cd /d "%~dp0"
git add .
git commit -m "Atualização do sistema de biblioteca - documentação e melhorias"
git push
pause

