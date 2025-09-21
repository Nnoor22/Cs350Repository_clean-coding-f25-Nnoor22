package edu.odu.cs.cs350;

/**
 * The {@code SoundEx} class computes phonetic encodings of words using a
 * variant of the Soundex algorithm. This allows words to be compared based on
 * how they sound rather than how they are spelled. Such encodings are useful in
 * applications like spell checkers, predictive typing systems, and dictionary
 * lookups.
 */
public class SoundEx {

    /**
     * Substitution rules for prefixes.
     */
    private static final Substitutions[] PREFIX_SUBSTITUTIONS = {
            new Substitutions("hough", "h5"),
            new Substitutions("cough", "kof"),
            new Substitutions("chough", "sof"),
            new Substitutions("laugh", "laf"),
            new Substitutions("rough", "ruf"),
            new Substitutions("tough", "tuf"),
            new Substitutions("enough", "enuf"),
            new Substitutions("trough", "trof"),
            new Substitutions("ps", "s"),
            new Substitutions("pt", "t"),
            new Substitutions("pn", "n"),
            new Substitutions("mn", "n"),
            new Substitutions("wr", "r"),
            new Substitutions("kn", "n"),
            new Substitutions("gn", "n"),
            new Substitutions("x", "z"),
            new Substitutions("ce", "se"),
            new Substitutions("ci", "si"),
            new Substitutions("cy", "sy"),
            new Substitutions("ch", "sh"),
            new Substitutions("c", "k")
    };

    /**
     * Substitution rules for suffixes.
     */
    private static final Substitutions[] SUFFIX_SUBSTITUTIONS = {
            new Substitutions("gn", "n"),
            new Substitutions("gns", "ns"),
            new Substitutions("mb", "m")
    };

    /**
     * Substitution rules for inner parts of a word.
     */
    private static final Substitutions[] INNER_SUBSTITUTIONS = {
            new Substitutions("ce", "se"),
            new Substitutions("ci", "se"),
            new Substitutions("cy", "s"),
            new Substitutions("ch", "s"),
            new Substitutions("igha", "ifa"),
            new Substitutions("ugha", "ufa"),
            new Substitutions("gh", ""),
            new Substitutions("th", "H"),
            new Substitutions("ph", "f"),
            new Substitutions("sce", "se"),
            new Substitutions("sci", "si"),
            new Substitutions("scy", "sy"),
            new Substitutions("tia", "sa"),
            new Substitutions("tio", "so"),
            new Substitutions("x", "ks")
    };

    /**
     * Mapping from letters to encoded digits.
     */
    private static final String LETTER_ENCODING = "0bkd0fg00gklmn0pkrst0v0s0z";

    /**
     * Placeholder character used during encoding to represent ignored sounds.
     */
    private static final char ZERO_PLACEHOLDER = '0';

    /**
     * Computes a Soundex-like phonetic encoding for the given word.
     *
     * @param word the input string to encode
     * @return the Soundex-style encoded string, or an empty string if input is
     *         {@code null} or empty
     */
    public static String soundEx(final String word) {
        if (word == null || word.isEmpty()) {
            return "";
        }

        String processed = word.toLowerCase();
        processed = applyPrefixSubstitutions(processed);
        processed = applySuffixSubstitutions(processed);
        processed = applyInnerSubstitutions(processed);
        processed = encodeLetters(processed);
        processed = removeAdjacentDuplicates(processed);
        processed = removeZeros(processed);

        return processed;
    }

    /**
     * Apply prefix substitutions based on predefined rules.
     *
     * @param input the word to process
     * @return the word with prefix substitutions applied
     */
    private static String applyPrefixSubstitutions(String input) {
        for (Substitutions substitution : PREFIX_SUBSTITUTIONS) {
            if (input.startsWith(substitution.getKey())) {
                return substitution.getReplacement()
                        + input.substring(substitution.getKey().length());
            }
        }
        return input;
    }

    /**
     * Apply suffix substitutions based on predefined rules.
     *
     * @param input the word to process
     * @return the word with suffix substitutions applied
     */
    private static String applySuffixSubstitutions(String input) {
        for (Substitutions substitution : SUFFIX_SUBSTITUTIONS) {
            if (input.endsWith(substitution.getKey())) {
                return input.substring(0, input.length() - substitution.getKey().length())
                        + substitution.getReplacement();
            }
        }
        return input;
    }

    /**
     * Apply inner substitutions based on predefined rules.
     *
     * @param input the word to process
     * @return the word with inner substitutions applied
     */
    private static String applyInnerSubstitutions(String input) {
        StringBuilder result = new StringBuilder();
        result.append(input.charAt(0));
        int index = 1;

        while (index < input.length()) {
            boolean matched = false;
            for (Substitutions substitution : INNER_SUBSTITUTIONS) {
                String key = substitution.getKey();
                if (index <= input.length() - key.length()) {
                    String substring = input.substring(index, index + key.length());
                    if (substring.equals(key)) {
                        result.append(substitution.getReplacement());
                        index += key.length();
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched) {
                result.append(input.charAt(index));
                index++;
            }
        }
        return result.toString();
    }

    /**
     * Encodes letters into digits based on phonetic similarity.
     *
     * @param input the word to encode
     * @return the word with encoded letters
     */
    private static String encodeLetters(String input) {
        StringBuilder encoded = new StringBuilder();
        encoded.append(input.charAt(0));

        for (int i = 1; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= 'a' && c <= 'z') {
                encoded.append(LETTER_ENCODING.charAt(c - 'a'));
            } else {
                encoded.append(c);
            }
        }

        return encoded.toString();
    }

    /**
     * Removes adjacent duplicate characters from the input string.
     *
     * @param input the string to process
     * @return the string with adjacent duplicates removed
     */
    private static String removeAdjacentDuplicates(String input) {
        StringBuilder result = new StringBuilder();
        result.append(input.charAt(0));
        char lastChar = input.charAt(0);

        for (int i = 1; i < input.length(); i++) {
            char currentChar = input.charAt(i);
            if (currentChar != lastChar) {
                result.append(currentChar);
                lastChar = currentChar;
            }
        }

        return result.toString();
    }

    /**
     * Removes all occurrences of the placeholder character used during encoding.
     *
     * @param input the string to process
     * @return the string with placeholder characters removed
     */
    private static String removeZeros(String input) {
        StringBuilder result = new StringBuilder();

        for (char c : input.toCharArray()) {
            if (c != ZERO_PLACEHOLDER) {
                result.append(c);
            }
        }

        return result.toString();
    }
}
