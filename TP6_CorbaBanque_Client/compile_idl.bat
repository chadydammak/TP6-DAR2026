@echo off
REM Genere les classes CORBA (Stub, POA, Helper, Holder) a partir de Banque.idl
cd /d "%~dp0src"
idlj -fall -v Banque.idl
pause
