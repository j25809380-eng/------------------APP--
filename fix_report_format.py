from __future__ import annotations

from pathlib import Path

import win32com.client as win32
from docx import Document
from docx.enum.style import WD_STYLE_TYPE
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Pt


ROOT = Path(__file__).resolve().parent
DOCX_NAME = "阶段性学习成果考核3_最终版.docx"


def set_style_font(style, latin: str, east_asia: str, size_pt: float, bold: bool | None = None):
    style.font.name = latin
    style.font.size = Pt(size_pt)
    if bold is not None:
        style.font.bold = bold
    rpr = style._element.get_or_add_rPr()
    rfonts = rpr.rFonts
    rfonts.set(qn("w:ascii"), latin)
    rfonts.set(qn("w:hAnsi"), latin)
    rfonts.set(qn("w:cs"), latin)
    rfonts.set(qn("w:eastAsia"), east_asia)


def ensure_heading3(doc: Document):
    try:
        style = doc.styles["Heading 3"]
    except KeyError:
        style = doc.styles.add_style("Heading 3", WD_STYLE_TYPE.PARAGRAPH)
    return style


def add_page_number_field(paragraph):
    run = paragraph.add_run()
    r = run._r

    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    r.append(fld_begin)

    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = "PAGE"
    r.append(instr)

    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    r.append(fld_sep)

    text = OxmlElement("w:t")
    text.text = "1"
    r.append(text)

    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    r.append(fld_end)


def main():
    path = ROOT / DOCX_NAME
    doc = Document(str(path))

    normal = doc.styles["Normal"]
    h1 = doc.styles["Heading 1"]
    h2 = doc.styles["Heading 2"]
    h3 = ensure_heading3(doc)

    set_style_font(normal, "Times New Roman", "SimSun", 12, bold=False)
    set_style_font(h1, "Times New Roman", "SimHei", 15, bold=True)
    set_style_font(h2, "Times New Roman", "SimHei", 14, bold=True)
    set_style_font(h3, "Times New Roman", "SimHei", 12, bold=True)

    # Paragraph formatting
    normal.paragraph_format.line_spacing = 1.5
    normal.paragraph_format.space_before = Pt(0)
    normal.paragraph_format.space_after = Pt(0)

    h1.paragraph_format.line_spacing = 1.0
    h1.paragraph_format.space_before = Pt(0)
    h1.paragraph_format.space_after = Pt(0)
    h1.paragraph_format.page_break_before = True

    h2.paragraph_format.line_spacing = 1.0
    h2.paragraph_format.space_before = Pt(0)
    h2.paragraph_format.space_after = Pt(0)
    h2.paragraph_format.page_break_before = False

    h3.paragraph_format.line_spacing = 1.0
    h3.paragraph_format.space_before = Pt(0)
    h3.paragraph_format.space_after = Pt(0)
    h3.paragraph_format.page_break_before = False

    # Apply direct paragraph formatting to visible body text.
    for p in doc.paragraphs:
        if p.style.name == "Normal":
            p.paragraph_format.line_spacing = 1.5
            p.paragraph_format.space_before = Pt(0)
            p.paragraph_format.space_after = Pt(0)
            for run in p.runs:
                run.font.name = "Times New Roman"
                run._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:cs"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:eastAsia"), "SimSun")
                run.font.size = Pt(12)
        elif p.style.name == "Heading 1":
            p.paragraph_format.page_break_before = True
            p.paragraph_format.line_spacing = 1.0
            for run in p.runs:
                run.font.name = "Times New Roman"
                run._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:cs"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:eastAsia"), "SimHei")
                run.font.size = Pt(15)
                run.font.bold = True
        elif p.style.name == "Heading 2":
            p.paragraph_format.page_break_before = False
            p.paragraph_format.line_spacing = 1.0
            for run in p.runs:
                run.font.name = "Times New Roman"
                run._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:cs"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:eastAsia"), "SimHei")
                run.font.size = Pt(14)
                run.font.bold = True
        elif p.style.name == "Heading 3":
            p.paragraph_format.page_break_before = False
            p.paragraph_format.line_spacing = 1.0
            for run in p.runs:
                run.font.name = "Times New Roman"
                run._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:cs"), "Times New Roman")
                run._element.rPr.rFonts.set(qn("w:eastAsia"), "SimHei")
                run.font.size = Pt(12)
                run.font.bold = True

    # Page number in footer.
    section = doc.sections[0]
    footer = section.footer
    footer_para = footer.paragraphs[0]
    footer_para.clear()
    footer_para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    footer_para.paragraph_format.space_before = Pt(0)
    footer_para.paragraph_format.space_after = Pt(0)
    footer_para.paragraph_format.line_spacing = 1.0
    for run in footer_para.runs:
        run.font.name = "Times New Roman"
        run._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
        run._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
        run._element.rPr.rFonts.set(qn("w:cs"), "Times New Roman")
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "SimSun")
        run.font.size = Pt(9)
    add_page_number_field(footer_para)

    doc.save(str(path))

    # Refresh fields in Word so TOC and page numbers render immediately.
    word = win32.DispatchEx("Word.Application")
    word.Visible = False
    word.DisplayAlerts = 0
    wdoc = word.Documents.Open(str(path), ReadOnly=False)
    try:
        if wdoc.TablesOfContents.Count > 0:
            wdoc.TablesOfContents(1).Update()
        wdoc.Fields.Update()
        wdoc.Save()
    finally:
        wdoc.Close(False)
        word.Quit()

    print(f"Formatted {path}")


if __name__ == "__main__":
    main()
