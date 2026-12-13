import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class Main {

    // 1. Очистка текста (исправлен возврат значения, чтобы список не был пустым)
    public static ArrayList<String> cleanText(String text) {
        if (text == null) {
            return new ArrayList<>();
        }
        text = text.toLowerCase();
        text = text.replace(".", "").replace(",", "").replace("!", "")
                .replace("?", "").replace(";", "").replace(":", "")
                .replace("\"", "").replace("'", "").replace("(", "")
                .replace(")", "").replace("\\", "");
        text = text.trim();
        text = text.replaceAll("\\s+", " ");
        text = text.trim();

        if (text.isEmpty()) {
            return new ArrayList<>();
        }

        String[] arraytext = text.split(" +");
        return new ArrayList<>(Arrays.asList(arraytext)); // ИСПРАВЛЕНО: теперь возвращаем слова
    }

    // 2. Разделение на 3-граммы (исправлено условие цикла для избежания ошибки)
    public static ArrayList<String> divide(ArrayList<String> arraytext) {
        ArrayList<String> result = new ArrayList<>();
        if (arraytext == null || arraytext.size() < 3) {
            return result;
        }
        for (int i = 0; i < arraytext.size() - 2; i++) { // ИСПРАВЛЕНО: < вместо <=
            String words = arraytext.get(i) + " " + arraytext.get(i + 1) + " " + arraytext.get(i + 2);
            result.add(words);
        }
        return result;
    }

    public static int counting(ArrayList<String> arraytext) {
        if (arraytext == null) return 0;
        return arraytext.size();
    }

    public static ArrayList<String> getUnique(ArrayList<String> list) {
        ArrayList<String> unique = new ArrayList<>();
        for(int i = 0; i < list.size(); i++) {
            String current = list.get(i);
            if(!unique.contains(current)) {
                unique.add(current);
            }
        }
        return unique;
    }

    public static int countFrequency(ArrayList<String> list, String target) {
        int count = 0;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(target)) {
                count++;
            }
        }
        return count;
    }

    public static double JaccardRatio(ArrayList<String> list1, ArrayList<String> list2) {
        ArrayList<String> unique1 = getUnique(list1);
        ArrayList<String> unique2 = getUnique(list2);

        int intersection = 0;
        for (int i = 0; i < unique1.size(); i++) {
            String item = unique1.get(i);
            for (int j = 0; j < unique2.size(); j++) {
                if (unique2.get(j).equals(item)) {
                    intersection++;
                    break;
                }
            }
        }

        int union = unique1.size() + unique2.size() - intersection;

        if (union == 0) {
            return 0.0;
        }

        return ((double) intersection / union) * 100.0;
    }

    // Чтение файлов ===
    public static String[] readFiles(String path1, String path2) {
        try {
            return new String[]{
                    Files.readString(Path.of(path1)),
                    Files.readString(Path.of(path2))
            };
        } catch (IOException e) {
            System.out.println("Файлы не найдены");
            return null;
        }
    }

    // Определение вердикта ===
    public static String getVerdict(double ngramJaccard) {
        if (ngramJaccard > 50.0) {
            return "HIGH SIMILARITY";
        } else if (ngramJaccard >= 20.0) {
            return "MODERATE SIMILARITY";
        } else {
            return "LOW SIMILARITY";
        }
    }

    // Вывод совпадающих фраз ===
    public static void printMatchedPhrases(ArrayList<String> uniqueN1, ArrayList<String> uniqueN2) {
        System.out.println("--- MATCHED PHRASES (3-GRAMS) ---");
        int matchIndex = 1;
        for (int i = 0; i < uniqueN1.size(); i++) {
            String phrase = uniqueN1.get(i);
            for (int j = 0; j < uniqueN2.size(); j++) {
                if (uniqueN2.get(j).equals(phrase)) {
                    System.out.println(matchIndex + ". \"" + phrase + "\"");
                    matchIndex++;
                    break;
                }
            }
        }
        System.out.println();
    }

    // Вывод общих ключевых слов ===
    public static void printSharedKeywords(ArrayList<String> uniqueW1, ArrayList<String> uniqueW2,
                                           ArrayList<String> words1, ArrayList<String> words2) {
        System.out.println("--- SHARED KEYWORDS (TOP FREQUENCY) ---");
        for (int i = 0; i < uniqueW1.size(); i++) {
            String word = uniqueW1.get(i);
            boolean isShared = false;
            for (int j = 0; j < uniqueW2.size(); j++) {
                if (uniqueW2.get(j).equals(word)) {
                    isShared = true;
                    break;
                }
            }
            if (isShared) {
                int count1 = countFrequency(words1, word);
                int count2 = countFrequency(words2, word);
                System.out.println("- " + word + " (A: " + count1 + ", B: " + count2 + ")");
            }
        }
    }

    public static void main(String[] args) {
        // Используем функцию 1
        String[] texts = readFiles("src/document/input/text_1.1.txt", "src/document/input/text_1.txt");
        if (texts == null) {
            return;
        }

        String text1 = texts[0];
        String text2 = texts[1];

        ArrayList<String> words1 = cleanText(text1);
        ArrayList<String> words2 = cleanText(text2);

        ArrayList<String> ngrams1 = divide(words1);
        ArrayList<String> ngrams2 = divide(words2);

        double wordJaccard = JaccardRatio(words1, words2);
        double ngramJaccard = JaccardRatio(ngrams1, ngrams2);

        // Используем функцию 2
        String verdict = getVerdict(ngramJaccard);

        // Расчет пересечений и объединений для слов (оставлено в main, так как нужно для вывода)
        ArrayList<String> uniqueW1 = getUnique(words1);
        ArrayList<String> uniqueW2 = getUnique(words2);
        int intersectW = 0;
        for (int i = 0; i < uniqueW1.size(); i++) {
            for (int j = 0; j < uniqueW2.size(); j++) {
                if (uniqueW2.get(j).equals(uniqueW1.get(i))) {
                    intersectW++;
                    break;
                }
            }
        }
        int unionW = uniqueW1.size() + uniqueW2.size() - intersectW;

        // Расчет пересечений и объединений для фраз
        ArrayList<String> uniqueN1 = getUnique(ngrams1);
        ArrayList<String> uniqueN2 = getUnique(ngrams2);
        int intersectN = 0;
        for (int i = 0; i < uniqueN1.size(); i++) {
            for (int j = 0; j < uniqueN2.size(); j++) {
                if (uniqueN2.get(j).equals(uniqueN1.get(i))) {
                    intersectN++;
                    break;
                }
            }
        }
        int unionN = uniqueN1.size() + uniqueN2.size() - intersectN;

        // 5. Generation of Structured Plagiarism Report
        System.out.println("=== PLAGIARISM & SIMILARITY REPORT ===");
        System.out.println("Document A: doc_a.txt (" + counting(words1) + " words)");
        System.out.println("Document B: doc_b.txt (" + counting(words2) + " words)");
        System.out.println();
        System.out.println("--- SIMILARITY METRICS ---");
        System.out.printf("Unique Word Similarity (Jaccard):   %.2f%% (%d / %d unique words)%n", wordJaccard, intersectW, unionW);
        System.out.printf("3-Gram Phrase Similarity (Jaccard): %.2f%% (%d / %d phrases)%n", ngramJaccard, intersectN, unionN);
        System.out.println("Overall Risk Verdict:               " + verdict);
        System.out.println();

        // Используем  функцию 3
        printMatchedPhrases(uniqueN1, uniqueN2);

        // Используем  функцию 4
        printSharedKeywords(uniqueW1, uniqueW2, words1, words2);
    }
}