const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');
const { marked } = require('marked');

const projectRoot = path.resolve(__dirname, '..');
const mdPath = path.join(projectRoot, 'PROJECT_DOCUMENTATION_PRD_SRS_ARCHITECTURE.md');
const outHtmlPath = path.join(projectRoot, 'PROJECT_DOCUMENTATION.html');
const outPdfPath = path.join(projectRoot, 'Local_Job_Connect_PRD_SRS_Architecture.pdf');

console.log('Reading Markdown:', mdPath);
let mdContent = fs.readFileSync(mdPath, 'utf8');

// Function to convert image relative paths to base64 data URIs
function inlineImages(markdown) {
  return markdown.replace(/!\[(.*?)\]\((.*?)\)/g, (match, alt, src) => {
    // If already data uri, skip
    if (src.startsWith('data:')) return match;
    
    // Clean path
    let relSrc = src.trim().replace(/^(\.\/|\/)/, '');
    let absPath = path.resolve(projectRoot, relSrc);
    
    if (fs.existsSync(absPath)) {
      const ext = path.extname(absPath).toLowerCase();
      let mimeType = 'image/png';
      if (ext === '.jpg' || ext === '.jpeg') mimeType = 'image/jpeg';
      else if (ext === '.svg') mimeType = 'image/svg+xml';
      else if (ext === '.webp') mimeType = 'image/webp';
      
      const b64 = fs.readFileSync(absPath).toString('base64');
      const dataUri = `data:${mimeType};base64,${b64}`;
      console.log(`Inlined image: ${relSrc} (${Math.round(b64.length / 1024)} KB)`);
      return `![${alt}](${dataUri})`;
    } else {
      console.warn('Image not found on disk:', absPath);
      return match;
    }
  });
}

console.log('Inlining images as base64...');
mdContent = inlineImages(mdContent);

// Configure marked
marked.setOptions({
  gfm: true,
  breaks: false
});

console.log('Parsing markdown to HTML...');
const bodyHtml = marked.parse(mdContent);

const htmlTemplate = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Local Job Connect - Engineering Documentation</title>
  <style>
    @page {
      size: A4 portrait;
      margin: 16mm 14mm 16mm 14mm;
    }

    * {
      box-sizing: border-box;
    }

    body {
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", "Nirmala UI", "Gautami", "Mangal", Arial, sans-serif;
      font-size: 10.5pt;
      line-height: 1.55;
      color: #1A1C18;
      background: #FFFFFF;
      margin: 0;
      padding: 0;
    }

    /* Titles and Headings */
    h1 {
      color: #1B4332;
      font-size: 20pt;
      font-weight: 800;
      margin-top: 24pt;
      margin-bottom: 10pt;
      line-height: 1.25;
      page-break-after: avoid;
    }

    /* Cover / Top Header */
    body > h1:first-of-type {
      font-size: 26pt;
      color: #1B4332;
      margin-top: 10pt;
      margin-bottom: 4pt;
      text-align: center;
      letter-spacing: -0.5px;
    }

    body > h2:first-of-type {
      font-size: 13pt;
      font-weight: 600;
      color: #2D6A4F;
      text-align: center;
      margin-top: 0;
      margin-bottom: 18pt;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    h2 {
      color: #1B4332;
      font-size: 14pt;
      font-weight: 700;
      margin-top: 20pt;
      margin-bottom: 8pt;
      border-bottom: 1.5px solid #E2E8F0;
      padding-bottom: 4pt;
      page-break-after: avoid;
    }

    h3 {
      color: #2D6A4F;
      font-size: 12pt;
      font-weight: 700;
      margin-top: 14pt;
      margin-bottom: 6pt;
      page-break-after: avoid;
    }

    h4 {
      color: #374151;
      font-size: 10.5pt;
      font-weight: 700;
      margin-top: 10pt;
      margin-bottom: 4pt;
      page-break-after: avoid;
    }

    p {
      margin-top: 0;
      margin-bottom: 8pt;
      text-align: justify;
    }

    /* Metadata Blockquote / Callouts */
    blockquote {
      background: #F4F7F4;
      border-left: 4px solid #1B4332;
      margin: 12pt 0;
      padding: 8pt 14pt;
      border-radius: 0 6px 6px 0;
      font-size: 10pt;
      color: #2D3748;
      page-break-inside: avoid;
    }

    blockquote p {
      margin: 3pt 0;
      text-align: left;
    }

    /* Table of Contents */
    ul {
      margin-top: 4pt;
      margin-bottom: 10pt;
      padding-left: 20pt;
    }

    li {
      margin-bottom: 3pt;
    }

    /* Tables */
    table {
      width: 100%;
      border-collapse: collapse;
      margin: 12pt 0;
      font-size: 9pt;
      page-break-inside: avoid;
    }

    th, td {
      border: 1px solid #D1D5DB;
      padding: 6pt 8pt;
      text-align: left;
      vertical-align: top;
    }

    th {
      background-color: #1B4332;
      color: #FFFFFF;
      font-weight: 600;
      font-size: 9pt;
    }

    tr:nth-child(even) td {
      background-color: #F9FAFB;
    }

    /* Image Display & Screenshot Grids */
    table td img {
      max-width: 100%;
      max-height: 290px;
      height: auto;
      display: block;
      margin: 4pt auto;
      border-radius: 6px;
      border: 1px solid #E5E7EB;
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
      object-fit: contain;
    }

    img {
      max-width: 100%;
      height: auto;
      display: block;
      margin: 8pt auto;
      border-radius: 6px;
    }

    /* Code Blocks and Preformatted Text */
    pre {
      background: #F3F4F6;
      border: 1px solid #E5E7EB;
      border-radius: 6px;
      padding: 8pt 10pt;
      font-family: Consolas, "Liberation Mono", Menlo, Courier, monospace;
      font-size: 8.5pt;
      line-height: 1.4;
      overflow-x: auto;
      white-space: pre;
      page-break-inside: avoid;
      color: #111827;
      margin: 8pt 0;
    }

    code {
      font-family: Consolas, "Liberation Mono", Menlo, Courier, monospace;
      font-size: 8.5pt;
      background: #E5E7EB;
      padding: 1.5pt 3pt;
      border-radius: 3px;
      color: #1E293B;
    }

    pre code {
      background: transparent;
      padding: 0;
      color: inherit;
    }

    /* Section Page Breaks */
    .page-break {
      page-break-before: always;
    }

    hr {
      border: none;
      border-top: 1px solid #E5E7EB;
      margin: 16pt 0;
    }

    strong {
      font-weight: 600;
      color: #111827;
    }

    a {
      color: #1B4332;
      text-decoration: none;
    }

    /* Badges */
    .badge {
      display: inline-block;
      padding: 2px 6px;
      font-size: 8pt;
      font-weight: 600;
      border-radius: 4px;
      background: #D1FAE5;
      color: #065F46;
    }
  </style>
</head>
<body>
  ${bodyHtml}
</body>
</html>`;

// Insert page break before Part 1, Part 2, Part 3, Part 4, and Section 1.6
let finalHtml = htmlTemplate
  .replace(/<h1>PART 1:/g, '<div class="page-break"></div><h1>PART 1:')
  .replace(/<h1>PART 2:/g, '<div class="page-break"></div><h1>PART 2:')
  .replace(/<h1>PART 3:/g, '<div class="page-break"></div><h1>PART 3:')
  .replace(/<h1>PART 4:/g, '<div class="page-break"></div><h1>PART 4:')
  .replace(/<h2>1\.6 Visual Interface/g, '<div class="page-break"></div><h2>1.6 Visual Interface');

fs.writeFileSync(outHtmlPath, finalHtml, 'utf8');
console.log('Generated styled HTML document:', outHtmlPath, `(${Math.round(fs.statSync(outHtmlPath).size / 1024)} KB)`);

// Find browser for printing
const chromeCandidates = [
  'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
  'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
  'C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe'
];

let browserPath = chromeCandidates.find(p => fs.existsSync(p));
if (!browserPath) {
  console.error('No suitable Chromium browser found for PDF generation.');
  process.exit(1);
}

console.log('Using browser:', browserPath);
console.log('Rendering PDF to:', outPdfPath);

const cmd = `"${browserPath}" --headless=new --disable-gpu --run-all-compositor-stages-before-draw --no-pdf-header-footer --print-to-pdf="${outPdfPath}" "${outHtmlPath}"`;

try {
  execSync(cmd, { stdio: 'inherit', timeout: 60000 });
  if (fs.existsSync(outPdfPath)) {
    const stats = fs.statSync(outPdfPath);
    console.log(`\nSUCCESS! PDF generated successfully: ${outPdfPath} (${(stats.size / (1024 * 1024)).toFixed(2)} MB)`);
  } else {
    console.error('PDF file was not created.');
    process.exit(1);
  }
} catch (err) {
  console.error('Error generating PDF:', err.message);
  process.exit(1);
}
