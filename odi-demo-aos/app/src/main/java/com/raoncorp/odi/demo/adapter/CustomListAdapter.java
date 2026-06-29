package com.raoncorp.odi.demo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;


import com.raoncorp.odi.demo.R;

import java.util.ArrayList;

public class CustomListAdapter extends BaseAdapter {

    private ArrayList<TenamtItem> listViewItemList = new ArrayList<TenamtItem>() ;
    public CustomListAdapter() {

    }

    // Adapter에 사용되는 데이터의 개수를 리턴. : 필수 구현
    @Override
    public int getCount() {
        return listViewItemList.size() ;
    }

    // position에 위치한 데이터를 화면에 출력하는데 사용될 View를 리턴. : 필수 구현
    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        final int pos = position;
        final Context context = parent.getContext();


        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.issuer_item, parent, false);
        }

        TextView textView_vcid = (TextView) convertView.findViewById(R.id.textview_tenantName) ;

        TenamtItem listViewItem = listViewItemList.get(position);
        textView_vcid.setText(listViewItem.getText());


        return convertView;
    }


    @Override
    public long getItemId(int position) {
        return position ;
    }


    @Override
    public Object getItem(int position) {
        return listViewItemList.get(position) ;
    }


    public void addItem(String tenantName) {
        TenamtItem item = new TenamtItem();
        item.setText(tenantName);
        listViewItemList.add(item);
    }

}
