package com.donkeymonkey.haki;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public final class HostActivity extends Activity implements UpdateService.Listener {
    static HostActivity visible;
    private String pendingInstall;
    private final List<String> stack = new ArrayList<String>();
    private String screen = "home";
    private String arg = "";
    private String phase = "encode";
    private int index;
    private final List<String> queue = new ArrayList<String>();
    private boolean revealed;
    private int remembered;
    private int missed;
    private int retries;
    private int answered;
    private String practiceMode = "";
    private int picked = -1;
    private final List<String> options = new ArrayList<String>();
    private final List<String> locked = new ArrayList<String>();
    private String matchPick = "";
    private String levelFilter = "beginner";
    private String format = "choice";
    private final Map<String, String> formats = new HashMap<String, String>();
    private final Random random = new Random();
    private boolean judgeTrue;
    private String judgeText = "";
    private String typed = "";
    private String heard = "";
    private boolean speechMiss;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        screen = "home";
        stack.add(screen + "\n" + arg);
        render();
        Intent update = new Intent(this, UpdateService.class);
        startService(update);
    }

    @Override
    protected void onResume() {
        super.onResume();
        visible = this;
        UpdateService.listener = this;
        if (pendingInstall != null && canInstallPackages()) {
            String path = pendingInstall;
            pendingInstall = null;
            installUpdate(path);
        }
    }

    @Override
    protected void onPause() {
        if (visible == this) visible = null;
        if (UpdateService.listener == this) UpdateService.listener = null;
        super.onPause();
    }

    void refresh() { render(); }

    @Override
    public void onUpdate() { render(); }

    @Override
    public void onBackPressed() {
        if (stack.size() > 1) {
            stack.remove(stack.size() - 1);
            String top = stack.get(stack.size() - 1);
            int split = top.indexOf('\n');
            screen = top.substring(0, split);
            arg = top.substring(split + 1);
            render();
            return;
        }
        super.onBackPressed();
    }

    private void go(String next, String nextArg) {
        HakiApp.speaker.stop();
        screen = next;
        arg = nextArg == null ? "" : nextArg;
        stack.add(screen + "\n" + arg);
        if ("study".equals(screen)) resetStudy();
        if ("review".equals(screen)) resetReview();
        render();
    }

    private void resetStudy() {
        phase = "encode";
        index = 0;
        queue.clear();
        revealed = false;
        remembered = 0;
        missed = 0;
        retries = 0;
        answered = 0;
        picked = -1;
        options.clear();
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        if (lesson == null) return;
        for (int i = 0; i < lesson.items.size(); i++) queue.add(lesson.items.get(i).id);
        dealFormats();
        preparePrompt();
        if (straightToQuestion()) {
            phase = "check";
            cueQuestion();
        }
    }

    private void resetReview() {
        phase = "recall";
        index = 0;
        revealed = false;
        retries = 0;
        answered = 0;
        queue.clear();
        queue.addAll(HakiApp.db.dueIds(HakiApp.pack));
        Collections.shuffle(queue);
        if (queue.size() > 15) queue.subList(15, queue.size()).clear();
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.SAND);
        LinearLayout root = Ui.column(this);
        int pad = Ui.dp(this, Ui.tablet(this) ? 40 : 18);
        root.setPadding(pad, pad, pad, Ui.dp(this, 28));
        if (!"home".equals(screen) && !"welcome".equals(screen)) {
            root.addView(Ui.button(this, "رجوع", false, new View.OnClickListener() {
                @Override public void onClick(View v) { onBackPressed(); }
            }));
            root.addView(Ui.gap(this, 12));
        }
        if ("welcome".equals(screen)) welcome(root);
        else if ("lessons".equals(screen)) lessons(root);
        else if ("study".equals(screen)) study(root);
        else if ("review".equals(screen)) review(root);
        else if ("practice".equals(screen)) practice(root);
        else if ("progress".equals(screen)) progress(root);
        else if ("settings".equals(screen)) settings(root);
        else home(root);
        scroll.addView(root);
        LinearLayout frame = Ui.column(this);
        frame.setBackgroundColor(Ui.SAND);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(scrollParams);
        frame.addView(scroll);
        frame.addView(menuBar());
        setContentView(frame);
    }

    private View menuBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.setBackgroundColor(Ui.PAPER);
        String active = "home";
        if ("lessons".equals(screen) || "study".equals(screen)) active = "lessons";
        else if ("review".equals(screen)) active = "review";
        else if ("practice".equals(screen)) active = "practice";
        else if ("settings".equals(screen)) active = "settings";
        else if ("progress".equals(screen)) active = "progress";
        bar.addView(tab("البيت", "home", active));
        bar.addView(tab("الدروس", "lessons", active));
        bar.addView(tab("مراجعة", "review", active));
        bar.addView(tab("تمرين", "practice", active));
        bar.addView(tab("الإعدادات", "settings", active));
        return bar;
    }

    private TextView tab(final String label, final String dest, String active) {
        boolean on = dest.equals(active);
        TextView view = Ui.label(this, label, 15, on ? 0xFFFFFAF3 : Ui.INK, true);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        view.setLayoutParams(params);
        int pad = Ui.dp(this, 10);
        view.setPadding(Ui.dp(this, 2), pad, Ui.dp(this, 2), pad);
        view.setMinHeight(Ui.dp(this, 64));
        view.setGravity(Gravity.CENTER);
        view.setBackgroundColor(on ? Ui.OLIVE : Ui.PAPER);
        view.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                HakiApp.speaker.stop();
                screen = dest;
                arg = "";
                stack.clear();
                stack.add(screen + "\n");
                if ("review".equals(dest)) resetReview();
                render();
            }
        });
        return view;
    }

    private void home(LinearLayout root) {
        root.addView(Ui.label(this, "حكي", 40, Ui.OLIVE, true));
        root.addView(Ui.label(this, "إنجليزي، وتمرين للذاكرة", 22, Ui.MUTED, false));
        root.addView(Ui.label(this, "بتسمع، بتحفظ، وبترجّع الكلمة.", 20, Ui.INK, false));
        root.addView(Ui.gap(this, 12));
        final Pack.Lesson next = HakiApp.pack.nextUnseen(HakiApp.db);
        if (next != null) {
            root.addView(Ui.label(this, "الدرس الجاي", 18, Ui.MUTED, true));
            root.addView(Ui.label(this, next.titleAr, 32, Ui.INK, true));
            root.addView(Ui.label(this, next.blurbAr, 18, Ui.MUTED, false));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "ابدأ الدرس", true, new View.OnClickListener() {
                @Override public void onClick(View v) { go("study", next.id); }
            }));
        }
        int due = HakiApp.db.dueCount(HakiApp.pack);
        root.addView(Ui.gap(this, 16));
        root.addView(Ui.label(this, "مراجعة اليوم: " + due, 24, Ui.INK, true));
        root.addView(Ui.gap(this, 8));
        root.addView(Ui.button(this, "ابدأ المراجعة", false, new View.OnClickListener() {
            @Override public void onClick(View v) { go("review", ""); }
        }));
        root.addView(Ui.gap(this, 16));
        root.addView(Ui.button(this, "تقدّمي", false, new View.OnClickListener() {
            @Override public void onClick(View v) { go("progress", ""); }
        }));
    }

    private TextView link(final String label, final String dest) {
        return Ui.button(this, label, false, new View.OnClickListener() {
            @Override public void onClick(View v) { go(dest, ""); }
        });
    }

    private void welcome(LinearLayout root) {
        root.addView(Ui.label(this, "حكي تمرين للإنجليزي وللذاكرة.", 32, Ui.INK, true));
        root.addView(Ui.gap(this, 8));
        root.addView(Ui.label(this, "بتسمع، بتحفظ، وبترجّع. الإحماء خفيف. المتقدّم بجملة أطول.", 22, Ui.MUTED, false));
        root.addView(Ui.gap(this, 12));
        root.addView(Ui.label(this, "قدّيش بدك الحرف؟", 22, Ui.INK, true));
        root.addView(sizeButton("كبير", 0));
        root.addView(Ui.gap(this, 8));
        root.addView(sizeButton("أكبر", 1));
        root.addView(Ui.gap(this, 8));
        root.addView(sizeButton("ضخم", 2));
        root.addView(Ui.gap(this, 12));
        root.addView(Ui.button(this, "يلا، أول درس", true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                HakiApp.prefs.welcomed(true);
                go("study", "sounds");
            }
        }));
    }

    private TextView sizeButton(String label, final int scale) {
        boolean on = HakiApp.prefs.scale() == scale;
        return Ui.button(this, label, on, new View.OnClickListener() {
            @Override public void onClick(View v) {
                HakiApp.prefs.scale(scale);
                render();
            }
        });
    }

    private void lessons(LinearLayout root) {
        root.addView(Ui.label(this, "الدروس", 34, Ui.INK, true));
        root.addView(Ui.label(this, "مستوى واحد كل مرة. الإحماء تركيز. المتوسط ذاكرة اليوم. المتقدّم حفظ جملة.", 18, Ui.MUTED, false));
        root.addView(Ui.gap(this, 8));
        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.addView(filterButton("إحماء", "beginner"));
        filters.addView(filterButton("متوسط", "intermediate"));
        filters.addView(filterButton("متقدّم", "advanced"));
        root.addView(filters);
        root.addView(Ui.gap(this, 10));
        for (int i = 0; i < HakiApp.pack.lessons.size(); i++) {
            final Pack.Lesson lesson = HakiApp.pack.lessons.get(i);
            if (!levelFilter.equals(lesson.level)) continue;
            int seen = 0;
            for (int j = 0; j < lesson.items.size(); j++) if (HakiApp.db.get(lesson.items.get(j).id).seen) seen++;
            TextView card = Ui.label(this, lesson.titleAr + "\n" + lesson.blurbAr + "\nشفت " + seen + " من " + lesson.items.size(), 20, Ui.INK, false);
            Ui.card(card, this);
            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { go("study", lesson.id); }
            });
            root.addView(card);
            root.addView(Ui.gap(this, 10));
        }
    }

    private TextView filterButton(String label, final String value) {
        TextView view = Ui.button(this, label, value.equals(levelFilter), new View.OnClickListener() {
            @Override public void onClick(View v) { levelFilter = value; render(); }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMarginStart(Ui.dp(this, 4));
        view.setLayoutParams(params);
        return view;
    }

    private void study(LinearLayout root) {
        final Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        if (lesson == null) {
            root.addView(Ui.label(this, "ما لقينا الدرس.", 24, Ui.INK, true));
            return;
        }
        int place = 1;
        int inLevel = 0;
        for (int i = 0; i < HakiApp.pack.lessons.size(); i++) {
            Pack.Lesson row = HakiApp.pack.lessons.get(i);
            if (!lesson.level.equals(row.level)) continue;
            inLevel++;
            if (row.id.equals(lesson.id)) place = inLevel;
        }
        root.addView(Ui.label(this, "درس " + place + " من " + inLevel + " · " + levelName(lesson.level), 18, Ui.OLIVE, true));
        if ("bridge".equals(phase)) {
            root.addView(Ui.gap(this, 12));
            root.addView(Ui.label(this, "هلق الذاكرة", 34, Ui.INK, true));
            root.addView(Ui.label(this, "رح تشوف المعنى بس. حاول تتذكّر الكلمة، وبعدين خبرني إذا رجعت.", 22, Ui.MUTED, false));
            root.addView(Ui.gap(this, 12));
            root.addView(Ui.button(this, "يلا", true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    phase = "recall";
                    revealed = false;
                    render();
                }
            }));
            return;
        }
        if ("done".equals(phase) || ("recall".equals(phase) && index >= queue.size())) {
            root.addView(Ui.label(this, "خلّصنا «" + lesson.titleAr + "»", 32, Ui.OLIVE, true));
            root.addView(Ui.label(this, "صح " + remembered + "، و" + missed + " رح ترجع بالمراجعة.", 22, Ui.INK, false));
            root.addView(Ui.gap(this, 10));
            Pack.Lesson upcoming = null;
            boolean passed = false;
            for (int i = 0; i < HakiApp.pack.lessons.size(); i++) {
                Pack.Lesson row = HakiApp.pack.lessons.get(i);
                if (row.id.equals(lesson.id)) {
                    passed = true;
                    continue;
                }
                if (passed && lesson.level.equals(row.level)) {
                    upcoming = row;
                    break;
                }
            }
            if (upcoming != null) {
                final String nextId = upcoming.id;
                root.addView(Ui.button(this, "الدرس الجاي: " + upcoming.titleAr, true, new View.OnClickListener() {
                    @Override public void onClick(View v) { go("study", nextId); }
                }));
                root.addView(Ui.gap(this, 8));
            }
            root.addView(link("كل الدروس", "lessons"));
            return;
        }
        final Pack.Item item = HakiApp.pack.items.get(queue.get(index));
        if (item == null) {
            root.addView(Ui.label(this, "ما لقينا الكلمة.", 24, Ui.INK, true));
            return;
        }
        root.addView(Ui.label(this, lesson.titleAr, 30, Ui.INK, true));
        root.addView(Ui.label(this, promptStep() + " " + (index + 1) + " من " + queue.size(), 18, Ui.MUTED, false));
        root.addView(Ui.gap(this, 8));
        if ("recall".equals(phase)) {
            drawMemory(root, item);
            root.addView(Ui.gap(this, 12));
            root.addView(link("كل الدروس", "lessons"));
            return;
        }
        if ("encode".equals(phase)) {
            root.addView(Ui.english(this, item.en, 40, true));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.english(this, item.exEn, 20, false));
            root.addView(Ui.gap(this, 8));
            hint(root, item);
            root.addView(Ui.gap(this, 10));
            root.addView(speakRow(item.en));
            root.addView(Ui.gap(this, 10));
            root.addView(Ui.button(this, "هلق السؤال", true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    HakiApp.speaker.speak(item.en, HakiApp.prefs.rate());
                    phase = "check";
                    picked = -1;
                    preparePrompt();
                    render();
                }
            }));
        } else if ("type".equals(format)) {
            drawType(root, item);
        } else if ("speak".equals(format)) {
            drawSpeak(root, item);
        } else if ("hold".equals(format)) {
            drawHold(root, item, lesson);
        } else if ("judge".equals(format)) {
            drawJudge(root, item);
        } else {
            drawChoice(root, item, lesson);
        }
        root.addView(Ui.gap(this, 12));
        root.addView(link("كل الدروس", "lessons"));
    }

    private String promptStep() {
        if ("encode".equals(phase)) return "اسمع واحفظ.";
        if ("hold".equals(format)) return "recall".equals(phase) ? "تدريب الذاكرة." : "اسمع واحفظ، وبعدين اختار.";
        if ("type".equals(format)) return "اكتب الكلمة بالإنجليزي.";
        if ("speak".equals(format)) return "قول الكلمة بصوت عالي.";
        if ("judge".equals(format)) return "recall".equals(phase) ? "هل الكلمة هي هيك؟" : "هاد المعنى صح؟";
        if ("recall".equals(phase)) return "تدريب الذاكرة. تذكّر الإنجليزي.";
        return "شو المعنى؟";
    }

    private void drawChoice(LinearLayout root, final Pack.Item item, Pack.Lesson lesson) {
        if ("recall".equals(phase)) {
            root.addView(Ui.label(this, item.ar, 30, Ui.INK, true));
            if (picked >= 0) root.addView(Ui.english(this, item.en, 36, true));
        } else if (lesson != null && "advanced".equals(lesson.level)) {
            root.addView(Ui.label(this, "اسمع واحفظ، وبعدين اختار.", 22, Ui.INK, true));
            root.addView(Ui.gap(this, 8));
            root.addView(speakRow(item.en));
            if (picked >= 0) {
                root.addView(Ui.english(this, item.en, 32, true));
                root.addView(Ui.label(this, item.ar, 22, Ui.INK, false));
            }
        } else {
            root.addView(Ui.english(this, item.en, 40, true));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.english(this, item.exEn, 20, false));
            if (picked >= 0) {
                root.addView(Ui.label(this, item.ar, 24, Ui.INK, false));
                root.addView(Ui.label(this, item.exAr, 18, Ui.MUTED, false));
            }
            root.addView(Ui.gap(this, 10));
            root.addView(speakRow(item.en));
        }
        root.addView(Ui.gap(this, 10));
        for (int i = 0; i < options.size(); i++) {
            final Pack.Item option = HakiApp.pack.items.get(options.get(i));
            if (option == null) continue;
            final boolean correct = option.id.equals(item.id);
            final boolean chosen = picked >= 0 && picked < options.size() && options.get(picked).equals(option.id);
            String text = "recall".equals(phase) ? option.en : option.ar;
            TextView button = "recall".equals(phase)
                ? Ui.english(this, text, 22, true)
                : Ui.button(this, text, picked >= 0 && correct, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (picked >= 0) return;
                        picked = options.indexOf(option.id);
                        render();
                    }
                });
            if ("recall".equals(phase)) {
                button.setMinHeight(Ui.dp(this, 64));
                button.setGravity(Gravity.CENTER);
                int pad = Ui.dp(this, 16);
                button.setPadding(pad, pad, pad, pad);
                button.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                button.setBackgroundColor(picked >= 0 && correct ? Ui.OLIVE : chosen ? Ui.CLAY_SOFT : Ui.PAPER);
                button.setTextColor(picked >= 0 && correct ? Ui.PAPER : Ui.INK);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (picked >= 0) return;
                        picked = options.indexOf(option.id);
                        render();
                    }
                });
            }
            if (picked >= 0 && chosen && !correct) {
                button.setText("غلط · " + text);
                button.setBackgroundColor(Ui.CLAY);
                button.setTextColor(0xFFFFFAF3);
            } else if (picked >= 0 && correct) {
                button.setBackgroundColor(Ui.OLIVE);
                button.setTextColor(0xFFFFFAF3);
            }
            root.addView(button);
            root.addView(Ui.gap(this, 8));
        }
        if (picked >= 0 && (picked >= options.size() || !item.id.equals(options.get(picked)))) {
            flag(root, "مو هيك. الصح: " + ("recall".equals(phase) ? item.en : item.ar));
        }
        if (picked >= 0) root.addView(nextButton(item, lesson));
    }

    private void drawHold(LinearLayout root, final Pack.Item item, final Pack.Lesson lesson) {
        boolean advanced = lesson != null && "advanced".equals(lesson.level);
        boolean recall = "recall".equals(phase);
        root.addView(Ui.label(this, advanced && !recall ? "اسمع الجملة واحفظها." : "اسمع واحفظ، وبعدين اختار.", 22, Ui.INK, true));
        if (recall) root.addView(Ui.label(this, item.ar, 28, Ui.INK, true));
        root.addView(Ui.gap(this, 8));
        root.addView(speakRow(advanced && !recall ? item.exEn : item.en));
        if (picked >= 0) {
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.english(this, advanced ? item.exEn : item.en, 28, true));
            root.addView(Ui.label(this, advanced ? item.exAr : item.ar, 20, Ui.MUTED, false));
        }
        root.addView(Ui.gap(this, 10));
        for (int i = 0; i < options.size(); i++) {
            final Pack.Item option = HakiApp.pack.items.get(options.get(i));
            if (option == null) continue;
            final boolean correct = option.id.equals(item.id);
            final boolean chosen = picked >= 0 && picked < options.size() && options.get(picked).equals(option.id);
            String text = advanced ? (recall ? option.exEn : option.exAr) : (recall ? option.en : option.ar);
            TextView button = recall || (advanced && recall)
                ? Ui.english(this, text, 20, true)
                : Ui.button(this, text, picked >= 0 && correct, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (picked >= 0) return;
                        picked = options.indexOf(option.id);
                        render();
                    }
                });
            if (recall) {
                button.setMinHeight(Ui.dp(this, 64));
                button.setGravity(Gravity.CENTER);
                int pad = Ui.dp(this, 16);
                button.setPadding(pad, pad, pad, pad);
                button.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                button.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (picked >= 0) return;
                        picked = options.indexOf(option.id);
                        render();
                    }
                });
            }
            if (picked >= 0 && chosen && !correct) {
                button.setText("غلط · " + text);
                button.setBackgroundColor(Ui.CLAY);
                button.setTextColor(0xFFFFFAF3);
            } else if (picked >= 0 && correct) {
                button.setBackgroundColor(Ui.OLIVE);
                button.setTextColor(0xFFFFFAF3);
            }
            root.addView(button);
            root.addView(Ui.gap(this, 8));
        }
        if (picked >= 0 && (picked >= options.size() || !item.id.equals(options.get(picked)))) {
            String right = advanced ? (recall ? item.exEn : item.exAr) : (recall ? item.en : item.ar);
            flag(root, "مو هيك. الصح: " + right);
        }
        if (picked >= 0) root.addView(nextButton(item, lesson));
    }

    private void drawType(LinearLayout root, final Pack.Item item) {
        root.addView(Ui.label(this, item.ar, 30, Ui.INK, true));
        root.addView(Ui.gap(this, 8));
        root.addView(speakRow(item.en));
        if (picked < 0) {
            final EditText field = new EditText(this);
            field.setText(typed);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
            field.setMinHeight(Ui.dp(this, 72));
            field.setSingleLine(true);
            field.setHint("اكتب هون");
            field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            field.setImeOptions(EditorInfo.IME_ACTION_DONE);
            field.setTextDirection(View.TEXT_DIRECTION_LTR);
            field.setGravity(Gravity.CENTER);
            field.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) { typed = s.toString(); }
            });
            root.addView(Ui.gap(this, 8));
            root.addView(field);
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "صحّح", true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    typed = field.getText().toString();
                    picked = sameEnglish(typed, item.en) ? 0 : 1;
                    render();
                }
            }));
            return;
        }
        root.addView(Ui.gap(this, 8));
        root.addView(Ui.english(this, item.en, 36, true));
        root.addView(Ui.label(this, item.exAr, 18, Ui.MUTED, false));
        if (picked != 0) flag(root, "مو هيك. الصح: " + item.en);
        root.addView(nextButton(item, HakiApp.pack.lesson(arg)));
    }

    private void drawSpeak(LinearLayout root, final Pack.Item item) {
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        boolean advanced = lesson != null && "advanced".equals(lesson.level);
        if ("recall".equals(phase) || advanced) root.addView(Ui.label(this, item.ar, 30, Ui.INK, true));
        else root.addView(Ui.english(this, item.en, 40, true));
        root.addView(Ui.gap(this, 8));
        root.addView(speakRow(item.en));
        if (picked < 0) {
            root.addView(Ui.gap(this, 10));
            root.addView(Ui.button(this, "احكي", true, new View.OnClickListener() {
                @Override public void onClick(View v) { listenForWord(); }
            }));
            if (speechMiss) {
                root.addView(Ui.gap(this, 8));
                root.addView(Ui.label(this, "إذا الصوت ما اشتغل، قول الكلمة واضغط قلتها.", 18, Ui.MUTED, false));
                root.addView(Ui.button(this, "قلتها", false, new View.OnClickListener() {
                    @Override public void onClick(View v) { picked = 0; render(); }
                }));
            }
            return;
        }
        if ("recall".equals(phase) || picked != 0) {
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.english(this, item.en, 36, true));
        }
        if (picked != 0) flag(root, heard.length() > 0 ? "مو هيك. سمعنا: " + heard + ". الصح: " + item.en : "مو هيك. الصح: " + item.en);
        root.addView(nextButton(item, HakiApp.pack.lesson(arg)));
    }

    private void drawJudge(LinearLayout root, final Pack.Item item) {
        if ("recall".equals(phase)) {
            root.addView(Ui.label(this, item.ar, 30, Ui.INK, true));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.label(this, "هل الكلمة هي:", 20, Ui.MUTED, false));
            root.addView(Ui.english(this, judgeText, 36, true));
        } else {
            Pack.Lesson lesson = HakiApp.pack.lesson(arg);
            if (lesson != null && "advanced".equals(lesson.level) && picked < 0) {
                root.addView(Ui.label(this, "اسمع واحفظ، وبعدين قرّر.", 22, Ui.INK, true));
            } else {
                root.addView(Ui.english(this, item.en, 40, true));
            }
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.label(this, "هاد المعنى صح؟", 22, Ui.INK, true));
            root.addView(Ui.label(this, judgeText, 28, Ui.INK, false));
        }
        root.addView(Ui.gap(this, 10));
        if (picked < 0) {
            root.addView(Ui.button(this, "صح", true, new View.OnClickListener() {
                @Override public void onClick(View v) { picked = 0; render(); }
            }));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "غلط", false, new View.OnClickListener() {
                @Override public void onClick(View v) { picked = 1; render(); }
            }));
            return;
        }
        boolean saidTrue = picked == 0;
        if (saidTrue != judgeTrue) {
            flag(root, "مو هيك. الصح: " + (judgeTrue ? "صح" : "غلط") + " · " + ("recall".equals(phase) ? item.en : item.ar));
        } else if ("recall".equals(phase)) {
            root.addView(Ui.english(this, item.en, 32, true));
        } else {
            root.addView(Ui.label(this, item.ar, 24, Ui.INK, false));
            root.addView(Ui.label(this, item.exAr, 18, Ui.MUTED, false));
        }
        root.addView(nextButton(item, HakiApp.pack.lesson(arg)));
    }

    private void drawMemory(LinearLayout root, final Pack.Item item) {
        root.addView(Ui.label(this, item.ar, 34, Ui.INK, true));
        if (!revealed) {
            root.addView(Ui.gap(this, 12));
            root.addView(Ui.button(this, "حاولت", true, new View.OnClickListener() {
                @Override public void onClick(View v) { revealed = true; render(); }
            }));
            return;
        }
        root.addView(Ui.gap(this, 8));
        root.addView(Ui.english(this, item.en, 36, true));
        hint(root, item);
        root.addView(Ui.gap(this, 10));
        root.addView(memoryGrade(item.id, "ما تذكّرتها", "again", false));
        root.addView(Ui.gap(this, 8));
        root.addView(memoryGrade(item.id, "تذكّرتها", "good", true));
        root.addView(Ui.gap(this, 8));
        root.addView(memoryGrade(item.id, "سهلة", "easy", false));
    }

    private TextView memoryGrade(final String id, String label, final String grade, boolean primary) {
        return Ui.button(this, label, primary, new View.OnClickListener() {
            @Override public void onClick(View v) { finishRecall(id, grade); }
        });
    }

    private void finishRecall(String id, String grade) {
        HakiApp.db.grade(id, grade);
        HakiApp.prefs.touchStreak();
        if ("again".equals(grade)) missed++;
        else remembered++;
        answered++;
        revealed = false;
        picked = -1;
        if (index + 1 >= queue.size()) phase = "done";
        else {
            index++;
            preparePrompt();
        }
        render();
    }

    private TextView nextButton(final Pack.Item item, final Pack.Lesson lesson) {
        int last = lesson == null ? queue.size() : lesson.items.size();
        String label = index + 1 >= queue.size() && "recall".equals(phase) ? "خلّص الدرس" : "check".equals(phase) && index + 1 >= last ? "يلا التذكّر" : "اللي بعد";
        return Ui.button(this, label, true, new View.OnClickListener() {
            @Override public void onClick(View v) { advanceStudy(item.id); }
        });
    }

    private void flag(LinearLayout root, String text) {
        TextView view = Ui.label(this, text, 22, 0xFFFFFAF3, true);
        view.setBackgroundColor(Ui.CLAY);
        int pad = Ui.dp(this, 12);
        view.setPadding(pad, pad, pad, pad);
        root.addView(Ui.gap(this, 8));
        root.addView(view);
        root.addView(Ui.gap(this, 8));
    }

    private void listenForWord() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "قول الكلمة");
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
            startActivityForResult(intent, 4401);
        } catch (Exception error) {
            speechMiss = true;
            render();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 4401) return;
        if (resultCode != RESULT_OK || data == null) {
            speechMiss = true;
            render();
            return;
        }
        java.util.ArrayList<String> list = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        Pack.Item item = index < queue.size() ? HakiApp.pack.items.get(queue.get(index)) : null;
        heard = list != null && !list.isEmpty() ? list.get(0) : "";
        boolean ok = false;
        if (item != null && list != null) {
            for (int i = 0; i < list.size(); i++) if (sameEnglish(list.get(i), item.en)) ok = true;
        }
        picked = ok ? 0 : 1;
        render();
    }

    private void advanceStudy(String id) {
        boolean correct = choseWell(id);
        if ("check".equals(phase)) {
            HakiApp.db.markSeen(id);
            if (correct) remembered++;
            else missed++;
            picked = -1;
            if (index + 1 >= queue.size()) {
                phase = "bridge";
                index = 0;
                Collections.shuffle(queue);
                revealed = false;
                preparePrompt();
            } else {
                index++;
                preparePrompt();
                if (straightToQuestion()) {
                    phase = "check";
                    cueQuestion();
                } else {
                    phase = "encode";
                }
            }
        } else {
            HakiApp.db.grade(id, correct ? "good" : "again");
            HakiApp.prefs.touchStreak();
            if (correct) remembered++;
            else missed++;
            answered++;
            picked = -1;
            if (index + 1 >= queue.size()) phase = "done";
            else {
                index++;
                preparePrompt();
            }
        }
        render();
    }

    private boolean choseWell(String id) {
        if ("judge".equals(format)) return picked == 0 ? judgeTrue : picked == 1 && !judgeTrue;
        if ("type".equals(format) || "speak".equals(format)) return picked == 0;
        return picked >= 0 && picked < options.size() && id.equals(options.get(picked));
    }

    private void dealFormats() {
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        String level = lesson == null ? "intermediate" : lesson.level;
        String[] kinds = "beginner".equals(level)
            ? new String[]{"choice", "choice", "hold", "type", "judge", "choice", "speak", "judge"}
            : "advanced".equals(level)
            ? new String[]{"hold", "hold", "type", "speak", "judge", "type", "speak", "choice"}
            : new String[]{"choice", "type", "speak", "judge", "hold", "choice", "type", "speak"};
        List<String> deck = new ArrayList<String>();
        while (deck.size() < queue.size()) {
            for (int i = 0; i < kinds.length && deck.size() < queue.size(); i++) deck.add(kinds[i]);
        }
        Collections.shuffle(deck, random);
        formats.clear();
        for (int i = 0; i < queue.size(); i++) formats.put(queue.get(i), deck.get(i));
    }

    private boolean straightToQuestion() {
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        boolean advanced = lesson != null && "advanced".equals(lesson.level);
        return advanced || "type".equals(format) || "speak".equals(format) || "hold".equals(format);
    }

    private void cueQuestion() {
        if (index >= queue.size()) return;
        Pack.Item item = HakiApp.pack.items.get(queue.get(index));
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        if (item == null) return;
        boolean sentence = "hold".equals(format) && lesson != null && "advanced".equals(lesson.level);
        HakiApp.speaker.speak(sentence ? item.exEn : item.en, HakiApp.prefs.rate());
    }

    private String levelName(String level) {
        if ("beginner".equals(level)) return "إحماء";
        if ("advanced".equals(level)) return "متقدّم";
        return "متوسط";
    }

    private void preparePrompt() {
        typed = "";
        heard = "";
        speechMiss = false;
        picked = -1;
        if (index >= queue.size()) return;
        Pack.Item item = HakiApp.pack.items.get(queue.get(index));
        if (item == null) return;
        String assigned = formats.get(item.id);
        format = assigned == null ? "choice" : assigned;
        fillLessonOptions();
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        boolean lie = random.nextBoolean();
        Pack.Item other = item;
        if (lesson != null && lesson.items.size() > 1) {
            int at = random.nextInt(lesson.items.size());
            other = lesson.items.get(at);
            if (other.id.equals(item.id)) other = lesson.items.get((at + 1) % lesson.items.size());
        }
        boolean recall = "recall".equals(phase);
        String claim = recall ? other.en : other.ar;
        String truth = recall ? item.en : item.ar;
        if (lie && !claim.equals(truth)) {
            judgeTrue = false;
            judgeText = claim;
        } else {
            judgeTrue = true;
            judgeText = truth;
        }
    }

    private static boolean sameEnglish(String heardText, String target) {
        String left = normEnglish(heardText);
        String right = normEnglish(target);
        if (left.length() == 0 || right.length() == 0) return false;
        if (left.equals(right)) return true;
        return (" " + left + " ").contains(" " + right + " ");
    }

    private static String normEnglish(String text) {
        String lower = text.toLowerCase(Locale.US).replaceAll("[^a-z0-9' ]", " ").replace("'", "");
        return lower.replaceAll("\\s+", " ").trim();
    }

    private void fillLessonOptions() {
        options.clear();
        if (index >= queue.size()) return;
        String answer = queue.get(index);
        options.add(answer);
        Pack.Lesson lesson = HakiApp.pack.lesson(arg);
        List<Pack.Item> pool = new ArrayList<Pack.Item>();
        if (lesson != null) pool.addAll(lesson.items);
        else pool.addAll(HakiApp.pack.all());
        Collections.shuffle(pool);
        for (int i = 0; i < pool.size() && options.size() < 4; i++) {
            if (!options.contains(pool.get(i).id)) options.add(pool.get(i).id);
        }
        Collections.shuffle(options);
    }

    private void hint(LinearLayout root, Pack.Item item) {
        root.addView(Ui.gap(this, 8));
        TextView box = Ui.label(this, "تلميح\n" + item.say + (item.tip.length() > 0 ? "\n" + item.tip : ""), 16, Ui.MUTED, false);
        box.setBackgroundColor(Ui.PAPER);
        int pad = Ui.dp(this, 12);
        box.setPadding(pad, pad, pad, pad);
        root.addView(box);
    }

    private LinearLayout speakRow(final String english) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView hear = Ui.button(this, "اسمع", true, new View.OnClickListener() {
            @Override public void onClick(View v) { HakiApp.speaker.speak(english, HakiApp.prefs.rate()); }
        });
        TextView slow = Ui.button(this, "ببطء", false, new View.OnClickListener() {
            @Override public void onClick(View v) { HakiApp.speaker.speak(english, 0.62f); }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMarginEnd(Ui.dp(this, 6));
        hear.setLayoutParams(params);
        slow.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(hear);
        row.addView(slow);
        return row;
    }

    private void review(LinearLayout root) {
        if (queue.isEmpty() || "done".equals(phase) || index >= queue.size()) {
            root.addView(Ui.label(this, queue.isEmpty() && answered == 0 ? "ما في مراجعة هلق" : "كفي هلق", 32, Ui.OLIVE, true));
            root.addView(Ui.label(this, queue.isEmpty() && answered == 0 ? "كمّل درس، والكلمات بترجع لحالا." : "راجعت " + answered + " كلمة.", 22, Ui.INK, false));
            root.addView(Ui.gap(this, 8));
            root.addView(link("الدروس", "lessons"));
            return;
        }
        final Pack.Item item = HakiApp.pack.items.get(queue.get(index));
        root.addView(Ui.label(this, "مراجعة اليوم", 32, Ui.INK, true));
        root.addView(Ui.label(this, (index + 1) + " من " + queue.size(), 18, Ui.MUTED, false));
        root.addView(Ui.label(this, item.ar, 28, Ui.INK, true));
        if (revealed) {
            root.addView(Ui.english(this, item.en, 36, true));
            hint(root, item);
            root.addView(speakRow(item.en));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "مرة تانية", false, new View.OnClickListener() {
                @Override public void onClick(View v) { gradeReview(item.id, "again"); }
            }));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "تذكّرتها", true, new View.OnClickListener() {
                @Override public void onClick(View v) { gradeReview(item.id, "good"); }
            }));
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "سهلة", false, new View.OnClickListener() {
                @Override public void onClick(View v) { gradeReview(item.id, "easy"); }
            }));
        } else {
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, "فرجيي الكلمة", true, new View.OnClickListener() {
                @Override public void onClick(View v) { revealed = true; render(); }
            }));
        }
    }

    private void gradeReview(String id, String grade) {
        HakiApp.db.grade(id, grade);
        HakiApp.prefs.touchStreak();
        if ("again".equals(grade) && retries < 8) {
            queue.add(id);
            retries++;
        }
        answered++;
        revealed = false;
        if (index + 1 >= queue.size() || answered >= 20) phase = "done";
        else index++;
        render();
    }

    private void practice(LinearLayout root) {
        if (practiceMode.length() == 0) {
            root.addView(Ui.label(this, "تمرين خفيف", 32, Ui.INK, true));
            root.addView(Ui.label(this, "التمرين ما بيغيّر موعد المراجعة.", 18, Ui.MUTED, false));
            root.addView(Ui.gap(this, 8));
            root.addView(modeButton("شوف الكلمة واختار المعنى", "recognize"));
            root.addView(Ui.gap(this, 8));
            root.addView(modeButton("شوف المعنى وتذكّر الكلمة", "recall"));
            root.addView(Ui.gap(this, 8));
            root.addView(modeButton("اسمع واختار", "listen"));
            return;
        }
        if (queue.isEmpty()) preparePractice();
        if (index >= queue.size()) {
            root.addView(Ui.label(this, "خلصت التمرين", 32, Ui.OLIVE, true));
            root.addView(Ui.label(this, "صح " + remembered + " من " + queue.size(), 22, Ui.INK, false));
            root.addView(Ui.button(this, "رجوع", false, new View.OnClickListener() {
                @Override public void onClick(View v) { practiceMode = ""; queue.clear(); render(); }
            }));
            return;
        }
        final Pack.Item item = HakiApp.pack.items.get(queue.get(index));
        root.addView(Ui.label(this, (index + 1) + " من " + queue.size(), 20, Ui.MUTED, true));
        if ("recall".equals(practiceMode)) root.addView(Ui.label(this, item.ar, 30, Ui.INK, true));
        else if ("listen".equals(practiceMode)) root.addView(speakRow(item.en));
        else root.addView(Ui.english(this, item.en, 36, true));
        root.addView(Ui.gap(this, 8));
        for (int i = 0; i < options.size(); i++) {
            final int choice = i;
            final Pack.Item option = HakiApp.pack.items.get(options.get(i));
            boolean right = picked >= 0 && option.id.equals(item.id);
            String text = "recall".equals(practiceMode) ? option.en : option.ar;
            TextView button = "recall".equals(practiceMode) ? Ui.english(this, text, 22, true) : Ui.label(this, text, 20, right || picked < 0 ? Ui.INK : Ui.MUTED, true);
            if ("recall".equals(practiceMode)) {
                button.setMinHeight(Ui.dp(this, 64));
                button.setGravity(android.view.Gravity.CENTER);
                button.setBackgroundColor(right ? Ui.OLIVE : Ui.PAPER);
                if (right) button.setTextColor(Ui.PAPER);
            }
            button.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (picked >= 0) return;
                    picked = choice;
                    if (option.id.equals(item.id)) remembered++;
                    render();
                }
            });
            boolean missedChoice = picked >= 0 && picked == choice && !right;
            if (missedChoice) {
                button.setText("غلط · " + text);
                button.setBackgroundColor(Ui.CLAY);
                button.setTextColor(0xFFFFFAF3);
            }
            if (!"recall".equals(practiceMode)) {
                TextView wrapped = Ui.button(this, missedChoice ? "غلط · " + text : text, right, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (picked >= 0) return;
                        picked = choice;
                        if (option.id.equals(item.id)) remembered++;
                        render();
                    }
                });
                if (missedChoice) {
                    wrapped.setBackgroundColor(Ui.CLAY);
                    wrapped.setTextColor(0xFFFFFAF3);
                }
                root.addView(wrapped);
            } else root.addView(button);
            root.addView(Ui.gap(this, 8));
        }
        if (picked >= 0) {
            boolean ok = item.id.equals(options.get(picked));
            TextView flag = ok
                ? Ui.label(this, "صح. " + item.en + " — " + item.ar, 22, Ui.OLIVE, true)
                : Ui.label(this, "مو هيك. الصح: " + item.ar, 22, 0xFFFFFAF3, true);
            if (!ok) {
                flag.setBackgroundColor(Ui.CLAY);
                int pad = Ui.dp(this, 12);
                flag.setPadding(pad, pad, pad, pad);
            }
            root.addView(flag);
            root.addView(Ui.button(this, index + 1 >= queue.size() ? "خلّص" : "اللي بعد", true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    picked = -1;
                    index++;
                    if (index < queue.size()) fillOptions();
                    render();
                }
            }));
        }
    }

    private TextView modeButton(String label, final String mode) {
        return Ui.button(this, label, true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                practiceMode = mode;
                preparePractice();
                render();
            }
        });
    }

    private void preparePractice() {
        queue.clear();
        List<Pack.Item> pool = new ArrayList<Pack.Item>();
        List<Pack.Item> all = HakiApp.pack.all();
        for (int i = 0; i < all.size(); i++) if (HakiApp.db.get(all.get(i).id).seen) pool.add(all.get(i));
        if (pool.size() < 4) {
            Pack.Lesson greet = HakiApp.pack.lesson("greetings");
            Pack.Lesson polite = HakiApp.pack.lesson("polite");
            if (greet != null) pool.addAll(greet.items);
            if (polite != null) pool.addAll(polite.items);
        }
        Collections.shuffle(pool);
        int limit = Math.min(8, pool.size());
        for (int i = 0; i < limit; i++) queue.add(pool.get(i).id);
        index = 0;
        picked = -1;
        remembered = 0;
        fillOptions();
    }

    private void fillOptions() {
        options.clear();
        if (index >= queue.size()) return;
        String answer = queue.get(index);
        options.add(answer);
        List<Pack.Item> all = HakiApp.pack.all();
        Collections.shuffle(all);
        for (int i = 0; i < all.size() && options.size() < 4; i++) {
            if (!options.contains(all.get(i).id)) options.add(all.get(i).id);
        }
        Collections.shuffle(options);
    }

    private void progress(LinearLayout root) {
        int seen = HakiApp.db.seenCount(HakiApp.pack);
        root.addView(Ui.label(this, "تقدّمك", 34, Ui.INK, true));
        root.addView(Ui.label(this, seen == 0 ? "لسا بكير. حتى كلمة وحدة اليوم بتفيد." : "شفت " + seen + " كلمة.", 22, Ui.INK, false));
        root.addView(Ui.label(this, "أيام ورا بعض: " + HakiApp.prefs.streak() + " · مراجعات: " + HakiApp.prefs.reviewed(), 18, Ui.MUTED, false));
        root.addView(Ui.gap(this, 8));
        String[] levels = {"beginner", "intermediate", "advanced"};
        for (int n = 0; n < levels.length; n++) {
            root.addView(Ui.label(this, levelName(levels[n]), 26, Ui.OLIVE, true));
            for (int i = 0; i < HakiApp.pack.lessons.size(); i++) {
                Pack.Lesson lesson = HakiApp.pack.lessons.get(i);
                if (!levels[n].equals(lesson.level)) continue;
                int count = 0;
                for (int j = 0; j < lesson.items.size(); j++) if (HakiApp.db.get(lesson.items.get(j).id).seen) count++;
                root.addView(Ui.label(this, lesson.titleAr + "  " + count + "/" + lesson.items.size(), 20, Ui.INK, false));
            }
            root.addView(Ui.gap(this, 8));
        }
    }

    private void settings(LinearLayout root) {
        root.addView(Ui.label(this, "الإعدادات", 34, Ui.INK, true));
        root.addView(Ui.label(this, "حجم الحرف", 22, Ui.INK, true));
        root.addView(sizeButton("كبير", 0));
        root.addView(Ui.gap(this, 8));
        root.addView(sizeButton("أكبر", 1));
        root.addView(Ui.gap(this, 8));
        root.addView(sizeButton("ضخم", 2));
        root.addView(Ui.gap(this, 12));
        root.addView(Ui.label(this, "سرعة الصوت", 22, Ui.INK, true));
        root.addView(rateButton("بطيء", 0.7f));
        root.addView(Ui.gap(this, 8));
        root.addView(rateButton("هادئ", 0.85f));
        root.addView(Ui.gap(this, 8));
        root.addView(rateButton("عادي", 1f));
        root.addView(Ui.gap(this, 12));
        root.addView(Ui.label(this, HakiApp.prefs.note(), 18, Ui.MUTED, false));
        root.addView(Ui.label(this, "نسخة التطبيق " + BuildConfig.VERSION_NAME + " · حصة " + HakiApp.pack.version, 16, Ui.MUTED, false));
        root.addView(Ui.gap(this, 8));
        root.addView(Ui.button(this, "تحقّق من تحديث الدروس", true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(HostActivity.this, UpdateService.class);
                intent.putExtra("force", true);
                startService(intent);
            }
        }));
        root.addView(Ui.gap(this, 8));
        root.addView(Ui.button(this, "تحديث التطبيق من المستودع", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(HostActivity.this, UpdateService.class);
                intent.putExtra("app", true);
                startService(intent);
            }
        }));
        String apk = getSharedPreferences("haki", MODE_PRIVATE).getString("apk", "");
        final String apkVersion = getSharedPreferences("haki", MODE_PRIVATE).getString("apkVersion", "");
        if (apk.length() > 0 && new File(apk).exists()) {
            final String path = apk;
            root.addView(Ui.gap(this, 8));
            root.addView(Ui.button(this, apkVersion.length() > 0 ? "ثبّت إصدار " + apkVersion : "ثبّت تحديث التطبيق", true, new View.OnClickListener() {
                @Override public void onClick(View v) { installUpdate(path); }
            }));
        }
        root.addView(Ui.gap(this, 12));
        root.addView(Ui.button(this, "امسح التقدّم", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                HakiApp.db.reset();
                HakiApp.prefs.resetProgress();
                render();
            }
        }));
    }

    private boolean canInstallPackages() {
        return android.os.Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls();
    }

    private void installUpdate(final String path) {
        if (!canInstallPackages()) {
            pendingInstall = path;
            HakiApp.prefs.note("شغّل «السماح من هذا المصدر». لما ترجع، بينفتح التثبيت لحاله.");
            Intent settings = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
            startActivity(settings);
            render();
            return;
        }
        pendingInstall = null;
        HakiApp.prefs.note("عم نفتح شاشة التثبيت…");
        render();
        new Thread(new Runnable() {
            @Override
            public void run() {
                commitInstall(path);
            }
        }).start();
    }

    private void commitInstall(String path) {
        PackageInstaller.Session session = null;
        try {
            File file = new File(path);
            PackageInstaller installer = getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
            }
            int sessionId = installer.createSession(params);
            session = installer.openSession(sessionId);
            InputStream input = new FileInputStream(file);
            OutputStream output = session.openWrite("haki.apk", 0, file.length());
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) >= 0) output.write(buffer, 0, read);
            session.fsync(output);
            input.close();
            output.close();
            session.commit(InstallReceiver.callback(this, sessionId).getIntentSender());
            session.close();
            session = null;
        } catch (Exception error) {
            if (session != null) {
                try { session.abandon(); } catch (Exception ignored) {}
                try { session.close(); } catch (Exception ignored) {}
            }
            HakiApp.prefs.note("ما قدرنا نفتح شاشة التثبيت.");
            runOnUiThread(new Runnable() {
                @Override
                public void run() { render(); }
            });
        }
    }

    private TextView rateButton(String label, final float rate) {
        boolean on = Math.abs(HakiApp.prefs.rate() - rate) < 0.02f;
        return Ui.button(this, label, on, new View.OnClickListener() {
            @Override public void onClick(View v) {
                HakiApp.prefs.rate(rate);
                render();
            }
        });
    }
}
