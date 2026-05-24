import csv
import json
import re
import sys
import unicodedata


INPUT_FILE = sys.argv[1] if len(sys.argv) > 1 else "nomenclator.csv"
OUTPUT_FILE = sys.argv[2] if len(sys.argv) > 2 else "nomenclator.json"

# Dacă e True, păstrează primul CIM găsit și ignoră duplicatele.
# Dacă e False, suprascrie cu ultima apariție.
KEEP_FIRST_DUPLICATE = True


def normalize_header(value):
    value = str(value or "").strip()
    value = unicodedata.normalize("NFD", value)
    value = "".join(ch for ch in value if unicodedata.category(ch) != "Mn")
    value = value.lower()
    value = re.sub(r"[^a-z0-9]", "", value)
    return value


def clean(value):
    if value is None:
        return ""
    return re.sub(r"\s+", " ", str(value).strip())


def get_value(row, *possible_columns):
    for column in possible_columns:
        normalized_column = normalize_header(column)

        for key, value in row.items():
            if normalize_header(key) == normalized_column:
                return clean(value)

    return ""


def detect_delimiter(file_path):
    with open(file_path, "r", encoding="utf-8-sig", newline="") as file:
        sample = file.read(4096)

    try:
        dialect = csv.Sniffer().sniff(sample, delimiters=[",", ";", "\t"])
        return dialect.delimiter
    except csv.Error:
        return ";"


def build_object(row):
    return {
        "denumireComerciala": get_value(
            row,
            "Denumire comerciala",
            "Denumire comercială",
            "denumireComerciala"
        ),
        "dci": get_value(row, "dci", "DCI"),
        "formaFarmaceutica": get_value(
            row,
            "formaFarmaceutica",
            "Forma farmaceutica",
            "Forma farmaceutică"
        ),
        "concentratie": get_value(row, "concentratie", "Concentratie", "Concentrație"),
        "firmaTaraProducatoareApp": get_value(
            row,
            "firmaTaraProducatoareApp",
            "Firma tara producatoare app",
            "Firma țara producătoare app"
        ),
        "firmaTaraDetinatoareApp": get_value(
            row,
            "firmaTaraDetinatoareApp",
            "Firma tara detinatoare app",
            "Firma țara deținătoare app"
        ),
        "codAtc": get_value(row, "codAtc", "Cod ATC"),
        "actiuneTerapeutica": get_value(
            row,
            "actiuneTerapeutica",
            "Actiune terapeutica",
            "Acțiune terapeutică"
        ),
        "prescriptie": get_value(row, "prescriptie", "Prescripție", "Prescriptie"),
        "nrDataAmbalajApp": get_value(row, "nrDataAmbalajApp", "Nr data ambalaj app"),
        "ambalaj": get_value(row, "ambalaj", "Ambalaj"),
        "volumAmbalaj": get_value(row, "volumAmbalaj", "Volum ambalaj"),
        "valabilitateAmbalaj": get_value(row, "valabilitateAmbalaj", "Valabilitate ambalaj"),
        "bulina": get_value(row, "bulina", "Bulină"),
        "diez": get_value(row, "diez"),
        "stea": get_value(row, "stea"),
        "triunghi": get_value(row, "triunghi"),
        "dreptunghi": get_value(row, "dreptunghi"),
        "dataActualizare": get_value(row, "dataActualizare", "Data actualizare")
    }


result = {}
duplicates = []
skipped_rows = []

delimiter = detect_delimiter(INPUT_FILE)

with open(INPUT_FILE, "r", encoding="utf-8-sig", newline="") as file:
    reader = csv.DictReader(file, delimiter=delimiter)

    for line_number, row in enumerate(reader, start=2):
        cim = get_value(row, "CIM", "codCim")

        if not cim:
            skipped_rows.append({
                "line": line_number,
                "reason": "CIM lipsă sau gol",
                "row": row
            })

            print(f"[SKIP] Linia {line_number}: nu am creat obiect JSON pentru că CIM lipsește.")
            print(f"       Row: {row}")
            continue

        if cim in result:
            duplicates.append({
                "line": line_number,
                "cim": cim,
                "denumire": get_value(row, "Denumire comerciala", "Denumire comercială", "denumireComerciala")
            })

            if KEEP_FIRST_DUPLICATE:
                print(f"[DUPLICATE SKIP] Linia {line_number}: CIM duplicat '{cim}'. Obiectul exista deja, păstrez prima apariție.")
                print(f"                 Denumire ignorată: {get_value(row, 'Denumire comerciala', 'Denumire comercială', 'denumireComerciala')}")
                continue
            else:
                print(f"[DUPLICATE OVERWRITE] Linia {line_number}: CIM duplicat '{cim}'. Suprascriu obiectul vechi.")

        obj = build_object(row)

        # Verificare extra: dacă obiectul nu are nici denumire, probabil rândul e invalid.
        if not obj["denumireComerciala"]:
            skipped_rows.append({
                "line": line_number,
                "reason": "Denumire comercială lipsă",
                "cim": cim,
                "row": row
            })

            print(f"[SKIP] Linia {line_number}: CIM '{cim}' are denumirea comercială lipsă. Nu creez obiect JSON.")
            print(f"       Row: {row}")
            continue

        result[cim] = obj


with open(OUTPUT_FILE, "w", encoding="utf-8") as file:
    json.dump(result, file, ensure_ascii=False, indent=2)


print("\n==============================")
print("EXPORT FINALIZAT")
print("==============================")
print(f"Fișier input: {INPUT_FILE}")
print(f"Fișier output: {OUTPUT_FILE}")
print(f"Delimiter detectat: {repr(delimiter)}")
print(f"Total obiecte JSON create: {len(result)}")
print(f"Total duplicate găsite: {len(duplicates)}")
print(f"Total rânduri ignorate: {len(skipped_rows)}")

if duplicates:
    print("\nDUPLICATE GĂSITE:")
    for duplicate in duplicates:
        print(f" - Linia {duplicate['line']} | CIM: {duplicate['cim']} | {duplicate['denumire']}")

if skipped_rows:
    print("\nRÂNDURI IGNORATE:")
    for skipped in skipped_rows:
        print(f" - Linia {skipped['line']} | Motiv: {skipped['reason']}")