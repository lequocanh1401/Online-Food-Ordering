@echo off
chcp 65001 >nul
title DANH GIA THUC NGHIEM HE THONG AI VA THUAT TOAN - UET / VNU THESIS

echo ==============================================================================
echo    DANH GIA THUC NGHIEM DINH LUONG HE THONG TRI TUE NHAN TAO (AI BENCHMARKS)
echo    De tai: Nen tang Thuong mai Dien tu F^&B Tich hop Quan tri Thong minh
echo    Sinh vien: Le Quoc Anh - MSSV: 23020005 (Khoa CNTT - DH Cong nghe, DHQGHN)
echo ==============================================================================
echo.

cd /d "%~dp0"

echo [*] Dang kich hoat bo Benchmark Suite doc lap...
echo.
python ai-benchmark\run_all_benchmarks.py

echo.
echo ==============================================================================
echo    DA HOAN TAT DO DAC DINH LUONG! 
echo    Ket qua chi tiet da duoc cap nhat tai: ai-benchmark\AI_BENCHMARK_REPORT.md
echo ==============================================================================
echo.
pause
