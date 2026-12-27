# PowerShell script to generate Vendora Master Documentation HTML and compile to PDF
$htmlFile = "$(Split-Path $PSScriptRoot)\report\vendora_documentation.html"
$pdfFile = "$(Split-Path $PSScriptRoot)\report\Vendora_Master_Project_Documentation.pdf"
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$tempProfile = "$env:TEMP\vendora_edge_pdf_profile"

Write-Host "Creating Vendora Master Documentation HTML..."
